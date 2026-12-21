package com.freefit.pulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import androidx.core.view.WindowCompat
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.*
import android.net.Uri
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import kotlin.math.*

val ink=Color(0xff0b0b14)
val panel=Color(0xff191926)
val mint=Color(0xff68f7de)
val lilac=Color(0xffb69aff)
val muted=Color(0xffacadc4)
val round=RoundedCornerShape(23.dp)
val tabs=listOf("Today","Train","Fuel","Trends","Hero")
val glyphs=listOf(Icons.Rounded.Dashboard, Icons.Rounded.FitnessCenter, Icons.Rounded.Restaurant, Icons.Rounded.Insights, Icons.Rounded.Shield)
val modes=listOf("Weights","Calisthenics","Skipping","HIIT","Rest","Meal","Weight")
val classes=listOf("Hybrid Warrior","Titan","Ranger","Monk","Assassin")
data class Log(val day:String,val mode:Int,val name:String,val a:Double,val b:Int){
    fun detail()=when(mode){
        0,1->"$a kg × $b"
        2->"$b jumps"
        3->"$b rounds"
        4->"Rest day"
        5->"${a.toInt()} kcal · $b g protein"
        else->"$a kg"
    }
}
fun score(rows:List<Log>)=rows.groupBy{it.day}.values.sumOf{day->
    (if(day.any{it.mode<=4}) 60 else 0)+(if(day.any{it.mode==5}) 30 else 0)+(if(day.any{it.mode==6}) 10 else 0)
}
fun rank(level:Int)=listOf("F","E","D","C","B","A","S","SS","SSS","EX")[listOf(10,20,30,45,60,75,100,150,200).count{level>=it}]
fun clock(ms:Long):String{
    val t=ms.coerceAtLeast(0)/1000
    return "%02d:%02d:%02d".format(t/3600,t/60%60,t%60)
}
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){
    super.onCreate(savedInstanceState)
    WindowCompat.setDecorFitsSystemWindows(window,false)
    window.statusBarColor=0
    window.navigationBarColor=0
    val prefs=getSharedPreferences("pulse",MODE_PRIVATE)
    setContent{
        MaterialTheme(colorScheme=darkColorScheme(primary=lilac,secondary=mint,background=ink,surface=panel,onSurface=Color.White)){
            Pulse(prefs)
        }
    }
 }
}

@Composable fun Title(s:String,size:Int=24,c:Color=Color.White)=Text(s,color=c,fontSize=size.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=(-0.5).sp)
@Composable fun Note(s:String,c:Color=muted)=Text(s,color=c,fontSize=14.sp,lineHeight=21.sp)
@Composable fun Tag(s:String,c:Color=mint)=Text(s.uppercase(),color=c,fontSize=11.sp,letterSpacing=1.4.sp,fontWeight=FontWeight.Bold)
@Composable fun Tile(mod:Modifier=Modifier,body:@Composable ColumnScope.()->Unit){
    Column(mod.fillMaxWidth().background(panel,round).border(1.dp,Color.White.copy(.065f),round).padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=body)
}
@Composable fun Action(s:String,mod:Modifier=Modifier,c:Color=mint,go:()->Unit){
    Button(go,modifier=mod.heightIn(min=50.dp),colors=ButtonDefaults.buttonColors(containerColor=c,contentColor=ink),shape=RoundedCornerShape(16.dp)){
        Text(s,fontWeight=FontWeight.Bold)
    }
}
@Composable fun Meter(value:Float){
    val p by animateFloatAsState(value.coerceIn(0f,1f),tween(750),label="fill")
    Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(Color.White.copy(.12f))){
        Box(Modifier.fillMaxHeight().fillMaxWidth(p).background(Brush.horizontalGradient(listOf(lilac,mint))))
    }
}

// Faceted winged crest with counter-rotating arcs and drifting sparks.
@Composable fun Crest(letter:String,mod:Modifier){
    val motion=rememberInfiniteTransition(label="orbit")
    val phase=motion.animateFloat(0f,360f,infiniteRepeatable(tween(16000,easing=LinearEasing)),label="phase")
    Box(mod,contentAlignment=Alignment.Center){
        Canvas(Modifier.fillMaxSize()){
            val t=phase.value
            val u=size.minDimension/200f
            translate(center.x,center.y){
                scale(u,u,Offset.Zero){
                    drawCircle(Brush.radialGradient(listOf(Color(0x996d32fa),Color.Transparent),Offset.Zero,99f),99f,Offset.Zero)
                    for(i in 0..25){
                        val a=(t+i*137)*PI/180
                        val r=65+i%7*5f
                        drawCircle(if(i%3==0) mint else lilac,if(i%4==0) 1.6f else .8f,Offset(cos(a).toFloat()*r,sin(a).toFloat()*r))
                    }
                    for(i in 0..3){
                        val r=68f+i*5
                        drawArc(if(i%2==0) mint else lilac,if(i%2==0) t+i*90 else -t+i*90,52f,false,Offset(-r,-r),Size(r*2,r*2),style=Stroke(1.6f))
                    }
                    fun facet(color:Color,vararg v:Int){
                        val path=Path()
                        path.moveTo(v[0].toFloat(),v[1].toFloat())
                        for(i in 2 until v.size step 2)path.lineTo(v[i].toFloat(),v[i+1].toFloat())
                        path.close()
                        drawPath(path,color)
                    }
                    for(side in listOf(-1f,1f))scale(side,1f,Offset.Zero){
                        facet(mint,32,-15,94,-46,72,-12,32,9)
                        facet(Color(0xff7962ed),32,15,74,-6,56,19,27,32)
                        facet(lilac,0,-60,46,-32,40,25,0,61)
                        facet(Color(0xff6335c9),0,-60,46,-32,0,-46)
                        facet(Color(0xff4922aa),0,61,40,25,0,43)
                        facet(Color(0xff241449),0,-46,36,-25,30,20,0,43)
                    }
                }
            }
        }
        Title(letter,36)
    }
}
@Composable fun Pulse(prefs:android.content.SharedPreferences){
 var tab by rememberSaveable{mutableIntStateOf(0)}
 var kind by rememberSaveable{mutableIntStateOf(-1)}
 val context=LocalContext.current
 val store=remember{Store.get(context)}
 val scope=rememberCoroutineScope()
 var snap by remember{mutableStateOf(Summary())}
 var revision by remember{mutableIntStateOf(0)}
 var offset by rememberSaveable{mutableIntStateOf(0)}
 var trash by rememberSaveable{mutableStateOf(false)}
 var busy by remember{mutableStateOf(false)}
 var failed by remember{mutableStateOf(false)}
 var issue by remember{mutableStateOf("")}
 var quiet by remember{mutableStateOf(prefs.getBoolean("quiet",false))}
 var lastBackup by remember{mutableStateOf(prefs.getString("backup",null))}
 var hero by remember{mutableIntStateOf(prefs.getInt("class",0).coerceIn(classes.indices))}
 var interval by remember{mutableLongStateOf(prefs.getLong("interval",0L))}
 var fast by remember{mutableLongStateOf(prefs.getLong("fast",0))}
 var now by remember{mutableLongStateOf(System.currentTimeMillis())}
 var message by remember{mutableStateOf("")}
 val ticking=(tab==1 && interval>0 && now-interval<240000) || (tab==2 && fast>0)
 LaunchedEffect(ticking,tab){while(true){now=System.currentTimeMillis();delay(if(ticking) 500L else 30000L)}}
 LaunchedEffect(message){if(message!=""){delay(3200);message=""}}
 val day=remember(now/1000){LocalDate.now()}
 val view=if(tab==3 && trash)5 else tab
 LaunchedEffect(day,view,revision,offset){
    try{
        val data=withContext(journalIO){
            store.migrate()
            store.summary(day.toString(),view,offset)
        }
        snap=data
        if(data.entries.isEmpty() && offset>0)offset=0
        failed=false
    }catch(e:CancellationException){throw e}
    catch(e:Exception){failed=true}
 }
 val xp=snap.xp
 val level=1+xp/200
 fun runJob(work:()->String){
    if(busy)return
    busy=true
    scope.launch{
       try{
          message=withContext(journalIO){work()}
          lastBackup=prefs.getString("backup",null)
          kind=-1
          offset=0
          revision++
       }catch(e:CancellationException){throw e}
       catch(e:Exception){issue="Operation failed. Check available space, file access and backup integrity. Keep your original files and try again."}
       finally{busy=false}
    }
 }
 val backup=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")){uri->
    if(uri!=null)runJob{
        val n=store.export(uri,false)
        prefs.edit().putString("backup",LocalDate.now().toString()).commit()
        "Verified $n entries"
    }
 }
 val csv=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")){uri->
    if(uri!=null)runJob{"Exported ${store.export(uri,true)} entries"}
 }
 var pending by rememberSaveable{mutableStateOf<String?>(null)}
 val restore=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->pending=uri?.toString()}
 if(pending!=null)AlertDialog(onDismissRequest={pending=null},title={Title("Merge backup?")},text={Note("New entries will be added. Existing entries and your bin stay unchanged. Only use your own FreeFit backup.")},
    confirmButton={TextButton({val uri=Uri.parse(pending!!);pending=null;runJob{"Added ${store.restore(uri)} entries"}}){Text("Merge")}},
    dismissButton={TextButton({pending=null}){Text("Cancel")}})
 if(issue!="")AlertDialog(onDismissRequest={issue=""},text={Note(issue)},confirmButton={TextButton({issue=""}){Text("OK")}})
 if(failed || snap.day.isEmpty()){
    Box(Modifier.fillMaxSize().background(ink).systemBarsPadding().padding(24.dp),contentAlignment=Alignment.Center){
        if(failed)Tile{
            Title("Journal unavailable")
            Note("Your files have been kept. Check free storage before retrying. Do not uninstall or clear app data.")
            Action("Retry"){failed=false;revision++}
        }else CircularProgressIndicator()
    }
    return
 }
 val kcal=snap.kcal
 val protein=snap.protein
 val weights=snap.weights
 BackHandler(tab!=0 && kind<0){tab=0;offset=0;trash=false}
 Scaffold(containerColor=ink,bottomBar={
    NavigationBar(containerColor=panel,tonalElevation=0.dp){
        tabs.forEachIndexed{i,label->
            NavigationBarItem(selected=tab==i,onClick={offset=0;trash=false;tab=i},icon={
                val z by animateFloatAsState(if(tab==i)1.12f else .94f,label="selected")
                Icon(glyphs[i],null,Modifier.scale(z))
            },label={Text(label)},colors=NavigationBarItemDefaults.colors(indicatorColor=Color(0xff353051),selectedIconColor=mint,selectedTextColor=mint))
        }
    }
 }){padding->
 Box(Modifier.fillMaxSize().padding(padding)){
 AnimatedContent(tab,transitionSpec={fadeIn()+slideInVertically{it/16} togetherWith fadeOut(tween(110))},label="pages"){page->
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(15.dp)){
    Row(verticalAlignment=Alignment.CenterVertically){
        Icon(Icons.Rounded.Bolt,null,tint=mint,modifier=Modifier.size(28.dp))
        Tag("FreeFit  /  Pulse",Color.White)
        Spacer(Modifier.weight(1f))
        Tag(day.format(DateTimeFormatter.ofPattern("EEE  dd MMM")),lilac)
    }
    Title(listOf("Hey, Adithiyaa","Training room","Food & fasting","Your progress","Your character")[page],29)
    if(page==0 || page==4){
        Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xff392567),Color(0xff1c173e),Color(0xff102832))),round).padding(18.dp)){
            Row(verticalAlignment=Alignment.CenterVertically){
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(7.dp)){
                    Tag("Rank ${rank(level)}  /  LV $level")
                    Title(classes[hero],22)
                    Note("${xp%200} / 200 XP",Color.White)
                }
                if(!quiet)Crest(rank(level),Modifier.size(138.dp)) else Title(rank(level),48,mint)
            }
            Meter(xp%200/200f)
        }
    }
    when(page){
      0->{
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
            Tile(Modifier.weight(1f).clickable{kind=5}){
                Tag("Nutrition  +");Title("$kcal kcal",20); Note("$protein g protein")
            }
            Tile(Modifier.weight(1f).clickable{kind=6}){
                Tag("Weight  +",lilac);Title(weights.lastOrNull()?.detail()?:"— kg",20);Note("Latest entry")
            }
        }
        Title("Daily quests",21)
        val done=snap.done
        Tile{
            Meter(done.count{it}/3f)
            listOf("Train or recover","Log a meal","Weigh in").forEachIndexed{i,label->
                Row(Modifier.fillMaxWidth().clickable{when(i){0->tab=1;1->kind=5;else->kind=6}}.padding(vertical=9.dp),verticalAlignment=Alignment.CenterVertically){
                    Icon(if(done[i]) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,null,tint=if(done[i])mint else muted)
                    Spacer(Modifier.width(12.dp));Text(label,Modifier.weight(1f))
                    Tag(if(done[i]) "Done" else "+${listOf(60,30,10)[i]} XP",if(done[i])mint else lilac)
                }
            }
        }
        Action("Open training room   →",Modifier.fillMaxWidth()){tab=1}
      }
      1->{
        Intervals(now,interval,{interval=it;prefs.edit().putLong("interval",it).apply()}){kind=3}
        Title("Log a session",21)
        modes.take(5).forEachIndexed{i,s->
            Row(Modifier.fillMaxWidth().background(panel,round).clickable{kind=i}.padding(18.dp),verticalAlignment=Alignment.CenterVertically){
                Icon(listOf(Icons.Rounded.FitnessCenter,Icons.Rounded.AccessibilityNew,Icons.Rounded.DirectionsRun,Icons.Rounded.Timer,Icons.Rounded.Hotel)[i],null,tint=lilac)
                Spacer(Modifier.width(14.dp));Title(s,18);Spacer(Modifier.weight(1f));Icon(Icons.Rounded.Add,null,tint=mint)
            }
        }
        Note("Busy today? Skip freely or log a rest day. Your existing XP stays with you.")
      }
      2->{
        Tile{
            Tag("Logged today");Title("$kcal kcal  ·  $protein g protein",22)
            Action("Add meal",Modifier.fillMaxWidth()){kind=5}
        }
        Tile{
            Tag("Optional fast",lilac)
            Title(if(fast==0L)"Timer off" else clock(now-fast),30)
            Action(if(fast==0L)"Start timer" else "End fast",c=lilac){
                fast=if(fast==0L) System.currentTimeMillis() else 0L
                prefs.edit().putLong("fast",fast).apply()
            }
        }
        Tile{
            Tag("Kitchen  /  6 cookies");Title("Banana oat cookies",20)
            Note("Mash 100 g banana. Mix with 60 g oats, 15 g peanut butter and cinnamon. Shape into six cookies and bake at 180°C for 15–20 minutes.")
            Action("Log one cookie · estimate"){kind=7}
        }
      }
      3->{
        Chart(weights)
        Tile{
            Tag("Your data  /  offline")
            Title("Back up your journal",20)
            Note("Last verified export · ${lastBackup?:"None"}")
            Note("Includes active entries only. Keep a copy outside your phone in a private location. Files are unencrypted.")
            Action("Save verified backup",Modifier.fillMaxWidth()){backup.launch("Pulse-$day-$now.pulse")}
            Row{
                TextButton({restore.launch(arrayOf("*/*"))}){Text("Restore backup")}
                TextButton({csv.launch("Pulse-$day.csv")}){Text("Export CSV")}
            }
            Note("CSV is for spreadsheets. Use the .pulse file to restore.")
        }
        Action("Add weigh-in",Modifier.fillMaxWidth()){kind=6}
      }
      4->{
        Tile{
            Tag("Device settings")
            Row(verticalAlignment=Alignment.CenterVertically){
                Text("Static rank badge",Modifier.weight(1f))
                Switch(quiet,{quiet=it;prefs.edit().putBoolean("quiet",it).apply()})
            }
            Note("Keep the badge still to reduce animation and battery use.")
        }
        Tag("Choose your class")
        classes.forEachIndexed{i,s->
            Row(Modifier.fillMaxWidth().background(if(i==hero)Color(0xff30294c) else panel,round).clickable{hero=i;prefs.edit().putInt("class",i).apply()}.padding(17.dp)){
                Text(s,Modifier.weight(1f));if(i==hero)Icon(Icons.Rounded.Check,null,tint=mint)
            }
        }
        Tile{
            Title("$xp lifetime XP")
            Note("Earn up to 100 XP per day. Every 200 XP adds a level. Class changes are cosmetic.")
            listOf(1,10,20,30,45,60,75,100,150,200).forEach{Tag("${rank(it)}    ·    Level $it",if(level>=it) mint else muted)}
        }
      }
    }
    if(page in 1..3){
        if(page==3)TextButton({trash=!trash;offset=0}){Text(if(trash)"Back to journal" else "Open recycle bin")}
        Title(if(page==3)if(trash)"Recycle bin" else "Progress sheet" else "Today's log",20)
        if(snap.view==view && snap.offset==offset && page==tab){
            val entries=snap.entries
            if(entries.isEmpty())Note(if(trash)"No removed entries." else "Your entries will appear here.")
            entries.take(20).forEach{(id,l)->
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                    Column(Modifier.weight(1f)){Tag(l.day,lilac);Title(l.name,17);Note(l.detail())}
                    if(trash)TextButton({runJob{store.hide(id,false);"Restored"}}){Text("Restore")}
                    else IconButton({runJob{store.hide(id,true);"Moved to Trends · Recycle bin"}}){Icon(Icons.Rounded.DeleteOutline,"Move to bin",tint=muted)}
                }
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                if(offset>0)TextButton({offset-=20}){Text("Newer")}
                if(entries.size>20)TextButton({offset+=20}){Text("Older")}
            }
        }
    }
    Spacer(Modifier.height(12.dp))
 }
 }
 AnimatedVisibility(message.isNotEmpty(),Modifier.align(Alignment.BottomCenter).padding(12.dp),enter=scaleIn()+fadeIn(),exit=fadeOut()){
    Text(message,Modifier.background(mint,CircleShape).padding(16.dp),color=ink,fontWeight=FontWeight.Bold)
 }
 }
 }
 if(kind>=0)Entry(kind,{kind=-1}){l->
    runJob{
        val before=store.summary(l.day,0,0).xp
        store.save(l)
        val after=store.summary(l.day,0,0).xp
        when{after/200>before/200->"Level up!  LV ${after/200+1}";after>before->"Quest complete   +${after-before} XP";else->"Saved to your log"}
    }
 }
 if(busy)AlertDialog(onDismissRequest={},confirmButton={},text={Row(verticalAlignment=Alignment.CenterVertically){CircularProgressIndicator();Spacer(Modifier.width(16.dp));Note("Updating journal…")}})
}

@Composable fun Entry(kind:Int,close:()->Unit,save:(Log)->Unit){
 val k=kind.coerceAtMost(6).let{if(kind==7)5 else it}
 var name by rememberSaveable{mutableStateOf(when(kind){7->"Banana oat cookie";0,1,5->"";else->modes[k]})}
 var a by rememberSaveable{mutableStateOf(when(kind){7->"68";1->"0";else->""})}
 var b by rememberSaveable{mutableStateOf(if(kind==7)"2" else "")}
 val first=listOf("Load (kg)","Added load (kg)","","","","Calories (kcal)","Body weight (kg)")[k]
 val second=listOf("Reps","Reps","Jumps","Rounds","","Protein (g)","")[k]
 val x=a.replace(',','.').toDoubleOrNull()?:-1.0
 val y=b.toIntOrNull()?:-1
 val valid=name.isNotBlank() && (first=="" || (x in 0.0..99999.0 && (k!=6 || x>0) && (k!=5 || x%1.0==0.0))) && (second=="" || y in (if(k==5)0 else 1)..99999)
 AlertDialog(onDismissRequest=close,title={Title(modes[k])},text={
    Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
        if(k==4)Note("Count today as a recovery day.")
        if(kind==7)Note("Estimated for one of six cookies. Adjust to your ingredients.")
        if(k<=1 || k==5)OutlinedTextField(name,{name=it.take(60)},label={Text(if(k==5)"Food" else "Exercise")},singleLine=true)
        if(first!="")OutlinedTextField(a,{a=it.take(8)},label={Text(first)},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal))
        if(second!="")OutlinedTextField(b,{b=it.take(5)},label={Text(second)},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))
    }
 },confirmButton={Button({save(Log(LocalDate.now().toString(),k,name.trim(),x.coerceAtLeast(0.0),y.coerceAtLeast(0)))},enabled=valid){Text("Save")}},
 dismissButton={TextButton(close){Text("Cancel")}})
}

@Composable fun Intervals(now:Long,start:Long,change:(Long)->Unit,log:()->Unit){
 val elapsed=if(start==0L)0 else ((now-start)/1000).toInt().coerceIn(0,240)
 val phase=elapsed%60
 val done=elapsed==240
 val active=phase<30
 val tint=if(active)mint else lilac
 val fraction by animateFloatAsState(if(done)1f else (phase%30)/30f,tween(650),label="seconds")
 Tile{
    Tag("HIIT   /   4 rounds   ·   30s on, 30s off")
    Row(verticalAlignment=Alignment.CenterVertically){
        Box(Modifier.size(112.dp),contentAlignment=Alignment.Center){
            Canvas(Modifier.fillMaxSize().padding(6.dp)){
                drawCircle(Color.White.copy(.1f),style=Stroke(6.dp.toPx()))
                drawArc(tint,-90f,360*fraction,false,style=Stroke(6.dp.toPx(),cap=StrokeCap.Round))
            }
            Title(if(done)"✓" else "${30-phase%30}s",28,tint)
        }
        Spacer(Modifier.width(18.dp))
        Column{
            Title(when{start==0L->"Ready?";done->"Complete";active->"Work";else->"Recover"})
            Note("Round ${min(4,1+elapsed/60)} of 4")
            Note("Choose your movement")
        }
    }
    Row{
        if(start==0L) Action("Start intervals",Modifier.fillMaxWidth()){change(System.currentTimeMillis())}
        else{
            Action("Reset",c=lilac){change(0)}
            Spacer(Modifier.width(8.dp))
            Action("Log rounds"){log()}
        }
    }
 }
}

@Composable fun Chart(points:List<Log>){
 Tile{
    Tag("Weight  /  last 30 logged days")
    Title(points.lastOrNull()?.detail()?:"No weigh-ins yet",30)
    if(points.size<2)Note("Log on two different days to see your trend.")
    else{
        val low=points.minOf{it.a}
        val high=points.maxOf{it.a}
        val progress=remember{Animatable(0f)}
        LaunchedEffect(points){progress.snapTo(0f);progress.animateTo(1f,tween(950))}
        Note("$low – $high kg")
        Canvas(Modifier.fillMaxWidth().height(145.dp).padding(6.dp)){
            for(i in 0..4)drawLine(Color.White.copy(.1f),Offset(0f,i*size.height/4),Offset(size.width,i*size.height/4))
            val coords=points.mapIndexed{i,l->Offset(size.width*i/points.lastIndex,
                if(high==low)size.height/2 else size.height*((high-l.a)/(high-low)).toFloat())}
            clipRect(-12f,-12f,(size.width+12f)*progress.value,size.height+12f){
                val path=Path().apply{moveTo(0f,coords.first().y);coords.drop(1).forEach{lineTo(it.x,it.y)}}
                drawPath(path,mint,style=Stroke(3.dp.toPx(),join=StrokeJoin.Round))
                path.lineTo(size.width,size.height);path.lineTo(0f,size.height);path.close()
                drawPath(path,Brush.verticalGradient(listOf(mint.copy(.25f),Color.Transparent)))
                coords.forEach{drawCircle(mint,3.dp.toPx(),it)}
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Note(points.first().day);Note(points.last().day)}
    }
 }
}

