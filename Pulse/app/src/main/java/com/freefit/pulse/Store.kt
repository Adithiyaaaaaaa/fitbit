package com.freefit.pulse

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.net.Uri
import java.util.UUID
import java.util.concurrent.Executors
import kotlinx.coroutines.asCoroutineDispatcher
import org.json.JSONArray

object Schema {
    val ddl=listOf(
        "CREATE TABLE journal(seq INTEGER PRIMARY KEY AUTOINCREMENT,uid TEXT UNIQUE NOT NULL,day TEXT NOT NULL,mode INTEGER NOT NULL,name TEXT NOT NULL,a REAL NOT NULL,b INTEGER NOT NULL,hidden INTEGER NOT NULL DEFAULT 0)",
        "CREATE INDEX by_day ON journal(hidden,day,seq)",
        "CREATE INDEX by_mode ON journal(hidden,mode,day,seq)",
        "CREATE INDEX by_seq ON journal(hidden,seq)",
        "CREATE TABLE daily(day TEXT PRIMARY KEY,train INTEGER DEFAULT 0,meal INTEGER DEFAULT 0,weigh INTEGER DEFAULT 0,kcal INTEGER DEFAULT 0,protein INTEGER DEFAULT 0)",
        "CREATE TABLE state(key TEXT PRIMARY KEY)",
        """CREATE TRIGGER added AFTER INSERT ON journal BEGIN
          INSERT OR IGNORE INTO daily(day) VALUES(NEW.day);
          UPDATE daily SET train=train+(NEW.mode<5),meal=meal+(NEW.mode=5),weigh=weigh+(NEW.mode=6),
          kcal=kcal+CAST(NEW.a AS INTEGER)*(NEW.mode=5),protein=protein+NEW.b*(NEW.mode=5)
          WHERE day=NEW.day; END""",
        """CREATE TRIGGER changed AFTER UPDATE OF hidden ON journal BEGIN
          UPDATE daily SET train=train+(OLD.hidden-NEW.hidden)*(NEW.mode<5),
          meal=meal+(OLD.hidden-NEW.hidden)*(NEW.mode=5),weigh=weigh+(OLD.hidden-NEW.hidden)*(NEW.mode=6),
          kcal=kcal+(OLD.hidden-NEW.hidden)*CAST(NEW.a AS INTEGER)*(NEW.mode=5),
          protein=protein+(OLD.hidden-NEW.hidden)*NEW.b*(NEW.mode=5)
          WHERE day=NEW.day; END"""
    )
    const val INSERT="INSERT OR IGNORE INTO journal(uid,day,mode,name,a,b) VALUES(?,?,?,?,?,?)"
    const val XP="SELECT coalesce(sum(60*(train>0)+30*(meal>0)+10*(weigh>0)),0) FROM daily"
    const val FIELDS="uid,day,mode,name,a,b"
    const val WEIGHTS="SELECT $FIELDS FROM journal WHERE seq IN (SELECT max(seq) FROM journal WHERE hidden=0 AND mode=6 GROUP BY day ORDER BY day DESC LIMIT 30) ORDER BY day"
    fun page(view:Int,offset:Int):String {
        val filter=when(view){
            1->"hidden=0 AND day=? AND mode<5"
            2->"hidden=0 AND day=? AND mode=5"
            5->"hidden=1"
            else->"hidden=0"
        }
        return "SELECT $FIELDS FROM journal WHERE $filter ORDER BY day DESC,seq DESC LIMIT 21 OFFSET $offset"
    }
}
data class Summary(val xp:Int=0,val done:List<Boolean> = listOf(false,false,false),
    val kcal:Long=0,val protein:Long=0,val weights:List<Log> = emptyList(),
    val entries:List<Record> = emptyList(),val day:String="",val view:Int=0,val offset:Int=0,
    val energy:List<Long> = List(7){0L},val habits:List<Boolean> = List(28){false},
    val lifts:List<Pair<String,Double>> = emptyList())

private fun Cursor.record()=Record(getString(0),Log(getString(1),getInt(2),getString(3),getDouble(4),getInt(5)))
private fun <T> SQLiteDatabase.atomic(body:()->T):T{
    beginTransaction()
    try {return body().also{setTransactionSuccessful()}} finally {endTransaction()}
}
val journalIO=Executors.newSingleThreadExecutor().asCoroutineDispatcher()
class Store private constructor(private val app:Context):SQLiteOpenHelper(
    app,"pulse.db",null,1,android.database.DatabaseErrorHandler {
        // Do not silently delete an unreadable journal.
        throw android.database.sqlite.SQLiteException("Journal needs recovery")
    }){
    companion object {
        private var instance:Store?=null
        @Synchronized fun get(c:Context)=instance?:Store(c.applicationContext).also{instance=it}
    }
    override fun onCreate(db:SQLiteDatabase)=Schema.ddl.forEach{db.execSQL(it)}
    override fun onUpgrade(db:SQLiteDatabase,old:Int,new:Int)=error("Unsupported journal version")
    private fun add(r:Record):Boolean{
        val l=r.log
        return writableDatabase.compileStatement(Schema.INSERT).use{
            it.bindString(1,r.id);it.bindString(2,l.day);it.bindLong(3,l.mode.toLong())
            it.bindString(4,l.name);it.bindDouble(5,l.a);it.bindLong(6,l.b.toLong())
            it.executeInsert()!=-1L
        }
    }
    fun migrate(){
        val db=writableDatabase
        val prefs=app.getSharedPreferences("pulse",Context.MODE_PRIVATE)
        if(!db.rawQuery("SELECT 1 FROM state WHERE key='v1'",null).use{it.moveToFirst()}){
            db.atomic{
                val data=JSONArray(prefs.getString("logs","[]")!!)
                repeat(data.length()){i->
                    val row=data.getJSONArray(i)
                    val id=UUID.nameUUIDFromBytes("v1/$i/$row".toByteArray()).toString()
                    check(add(Record(id,Log(row.getString(0),row.getInt(1),row.getString(2),row.getDouble(3),row.getInt(4)))))
                }
                db.execSQL("INSERT INTO state VALUES('v1')")
            }
        }
        if(prefs.contains("logs"))prefs.edit().remove("logs").commit()
    }
    fun save(l:Log){check(add(Record(UUID.randomUUID().toString(),l)))}
    fun hide(id:String,hidden:Boolean)=writableDatabase.execSQL("UPDATE journal SET hidden=? WHERE uid=?",arrayOf(if(hidden)1 else 0,id))
    fun summary(day:String,view:Int,offset:Int):Summary{
        val db=writableDatabase
        val xp=db.compileStatement(Schema.XP).use{it.simpleQueryForLong().toInt()}
        val totals=LongArray(5)
        db.rawQuery("SELECT train,meal,weigh,kcal,protein FROM daily WHERE day=?",arrayOf(day)).use{c->
            if(c.moveToFirst())repeat(5){totals[it]=c.getLong(it)}
        }
        val weights=mutableListOf<Log>()
        db.rawQuery(Schema.WEIGHTS,null).use{while(it.moveToNext())weights.add(it.record().log)}
        val rows=mutableListOf<Record>()
        if(view in 1..3 || view==5)db.rawQuery(Schema.page(view,offset),if(view in 1..2)arrayOf(day) else null).use{
            while(it.moveToNext())rows.add(it.record())
        }
        val end=java.time.LocalDate.parse(day)
        val energy=MutableList(7){0L}
        val habits=MutableList(28){false}
        db.rawQuery("SELECT day,kcal,train+meal+weigh FROM daily WHERE day BETWEEN ? AND ?",arrayOf(end.minusDays(27).toString(),day)).use{
            while(it.moveToNext()){
                val pos=(end.toEpochDay()-java.time.LocalDate.parse(it.getString(0)).toEpochDay()).toInt()
                habits[27-pos]=it.getLong(2)>0
                if(pos<7)energy[6-pos]=it.getLong(1)
            }
        }
        val lifts=mutableListOf<Pair<String,Double>>()
        if(view==3)db.rawQuery("SELECT name,max(a) FROM journal WHERE hidden=0 AND mode=0 GROUP BY name COLLATE NOCASE ORDER BY max(seq) DESC LIMIT 12",null).use{
            while(it.moveToNext())lifts.add(it.getString(0) to it.getDouble(1))
        }
        return Summary(xp,List(3){totals[it]>0},totals[3],totals[4],weights,rows,day,view,offset,energy,habits,lifts)
    }
    fun export(uri:Uri,csv:Boolean):Int{
        val resolver=app.contentResolver
        val n=requireNotNull(resolver.openOutputStream(uri,"wt")).bufferedWriter().use{out->
            writableDatabase.rawQuery("SELECT ${Schema.FIELDS} FROM journal WHERE hidden=0 ORDER BY seq",null).use{c->
                if(!csv)Archive.write(out){send->while(c.moveToNext())send(c.record())}
                else{
                    out.write("date,type,name,load_kg,reps,jumps,rounds,kcal,protein_g,weight_kg\r\n")
                    var count=0
                    while(c.moveToNext()){
                        val l=c.record().log
                        val cells=MutableList(10){""}
                        cells[0]=l.day;cells[1]=modes[l.mode]
                        cells[2]="\"'"+l.name.replace("\"","\"\"")+"\""
                        when(l.mode){
                            0,1->{cells[3]=l.a.toString();cells[4]=l.b.toString()}
                            2->cells[5]=l.b.toString()
                            3->cells[6]=l.b.toString()
                            5->{cells[7]=l.a.toInt().toString();cells[8]=l.b.toString()}
                            6->cells[9]=l.a.toString()
                        }
                        out.write(cells.joinToString(",")+"\r\n");count++
                    }
                    count
                }
            }
        }
        if(!csv)requireNotNull(resolver.openInputStream(uri)).bufferedReader().use{check(Archive.read(it){}==n)}
        return n
    }
    fun restore(uri:Uri):Int=writableDatabase.atomic{
        var n=0
        requireNotNull(app.contentResolver.openInputStream(uri)).bufferedReader().use{reader->
            Archive.read(reader){if(add(it))n++}
        }
        n
    }
}
