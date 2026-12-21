package com.freefit.pulse

import java.io.StringReader
import java.io.StringWriter
import java.sql.DriverManager
import java.time.LocalDate
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test

class DecadeTest {
    @Test fun archiveRoundTripAndDamage(){
        val r=Record(UUID.randomUUID().toString(),Log("2028-02-29",5,"தோசை + café\t🍌",310.0,12))
        val out=StringWriter()
        Archive.write(out){it(r)}
        val raw=out.toString()
        assertEquals(1,Archive.read(StringReader(raw)){assertEquals(r,it)})
        assertThrows(java.time.format.DateTimeParseException::class.java){
            Archive.read(StringReader(raw.replace("2028","2027"))){}
        }
        listOf(raw.dropLast(4),raw.replace("310","410"),raw+"x","x".repeat(1025)).forEach{s->
            assertThrows(IllegalArgumentException::class.java){Archive.read(StringReader(s)){}}
        }
    }
    @Test fun tenYearJournal(){
        Class.forName("org.sqlite.JDBC")
        DriverManager.getConnection("jdbc:sqlite::memory:").use{db->
            db.autoCommit=false
            val st=db.createStatement()
            fun n(sql:String)=st.executeQuery(sql).use{assertTrue(it.next());it.getInt(1)}
            Schema.ddl.forEach{st.execute(it)}
            val start=LocalDate.of(2027,1,1)
            val days=(start.plusYears(10).toEpochDay()-start.toEpochDay()).toInt()
            val out=StringWriter()
            val insert=db.prepareStatement(Schema.INSERT)
            fun add(r:Record){
                val l=r.log
                insert.setString(1,r.id); insert.setString(2,l.day); insert.setInt(3,l.mode)
                insert.setString(4,l.name); insert.setDouble(5,l.a); insert.setInt(6,l.b)
                insert.executeUpdate()
            }
            val count=Archive.write(out){send->
                repeat(days){d->
                    val day=start.plusDays(d.toLong()).toString()
                    repeat(30){i->
                        val mode=when(i){0,1->6;in 2..6->5;else->0}
                        val r=Record(UUID(0,(30*d+i).toLong()).toString(),Log(day,mode,"sample",90.0+i,6))
                        add(r); send(r)
                    }
                }
            }
            db.commit()
            assertEquals(days*30,count)
            assertEquals(days*100,n(Schema.XP))
            assertEquals(470,n("SELECT kcal FROM daily LIMIT 1"))
            assertEquals(30,n("SELECT count(*) FROM (${Schema.WEIGHTS})"))
            assertEquals(30,n("SELECT count(*) FROM (${Schema.WEIGHTS}) WHERE a=91"))
            assertEquals(21,n("SELECT count(*) FROM (${Schema.page(3,100000)})"))
            st.executeUpdate("UPDATE journal SET hidden=1 WHERE day='2027-01-01' AND mode=5")
            assertEquals(days*100-30,n(Schema.XP))
            assertEquals(0,n("SELECT kcal FROM daily WHERE day='2027-01-01'"))
            db.commit()
            val raw=out.toString()
            Archive.read(StringReader(raw),::add)
            assertEquals(count,n("SELECT count(*) FROM journal"))
            assertEquals(days*100-30,n(Schema.XP))
            st.executeUpdate("UPDATE journal SET hidden=0 WHERE hidden=1")
            assertEquals(days*100,n(Schema.XP))
            db.commit()
            st.executeUpdate("DELETE FROM journal")
            st.executeUpdate("DELETE FROM daily")
            db.commit()
            try{
                Archive.read(StringReader(raw.dropLast(9)),::add)
                fail("Accepted incomplete archive")
            }catch(e:IllegalArgumentException){db.rollback()}
            assertEquals(0,n("SELECT count(*) FROM journal"))
            assertEquals(count,Archive.read(StringReader(raw),::add))
            assertEquals(days*100,n(Schema.XP))
            assertEquals(count,n("SELECT count(*) FROM journal"))
            db.commit()
        }
    }
}

