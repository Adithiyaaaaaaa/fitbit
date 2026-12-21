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

import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import java.time.DayOfWeek
import java.util.Locale

val paper=Color(0xfffbf8f4)
val ink=Color(0xff11100f)
val panel=Color(0xfffffcf9)
val mint=Color(0xffff6208)
val lilac=Color(0xffb44300)
val muted=Color(0xff56514e)
val line=Color(0xffe0dbd5)
val peach=Color(0xffffe9d8)
val round=RoundedCornerShape(15.dp)
val tabs=listOf("Home","Train","Food","Progress","Profile")
val glyphs=listOf(Icons.Outlined.Home,Icons.Outlined.FitnessCenter,Icons.Outlined.Restaurant,Icons.Outlined.SignalCellularAlt,Icons.Outlined.Person)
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
    WindowCompat.getInsetsController(window,window.decorView).apply{isAppearanceLightStatusBars=true;isAppearanceLightNavigationBars=true}
    window.statusBarColor=0
    window.navigationBarColor=0
    val prefs=getSharedPreferences("pulse",MODE_PRIVATE)
    setContent{
        MaterialTheme(colorScheme=lightColorScheme(primary=lilac,secondary=mint,background=paper,surface=panel,onSurface=ink,onBackground=ink,surfaceVariant=peach,onSurfaceVariant=muted)){
            Pulse(prefs)
        }
    }
 }
}

@Composable fun Title(s:String,size:Int=24,c:Color=ink)=Text(s,color=c,fontSize=size.sp,lineHeight=(size*1.1).sp,fontWeight=FontWeight.Black,letterSpacing=(-size*.045).sp)
@Composable fun Note(s:String,c:Color=muted)=Text(s,color=c,fontSize=14.sp,lineHeight=19.sp)
@Composable fun Tag(s:String,c:Color=lilac)=Text(s.uppercase(),color=c,fontSize=11.sp,letterSpacing=1.sp,fontWeight=FontWeight.Bold)
@Composable fun Tile(mod:Modifier=Modifier,body:@Composable ColumnScope.()->Unit){
    Column(mod.fillMaxWidth().background(panel,round).border(1.dp,line,round).padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=body)
}
@Composable fun Action(s:String,mod:Modifier=Modifier,c:Color=ink,go:()->Unit){
    Button(go,modifier=mod.heightIn(min=46.dp),colors=ButtonDefaults.buttonColors(containerColor=c,contentColor=Color.White),shape=CircleShape,contentPadding=PaddingValues(horizontal=18.dp,vertical=10.dp)){
        Text(s,fontSize=16.sp,fontWeight=FontWeight.Bold,letterSpacing=(-.35).sp)
    }
}
@Composable fun Meter(value:Float){
    val p by animateFloatAsState(value.coerceIn(0f,1f),tween(650),label="fill")
    Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(line)){
        Box(Modifier.fillMaxHeight().fillMaxWidth(p).background(mint,CircleShape))
    }
}
@Composable fun Brand(){
 Row(verticalAlignment=Alignment.CenterVertically){
    Canvas(Modifier.size(30.dp,19.dp)){
        repeat(3){i->drawLine(ink,Offset(size.width*(.1f+i*.24f),size.height*.89f),Offset(size.width*(.41f+i*.24f),size.height*.12f),4.dp.toPx())}
    }
    Spacer(Modifier.width(4.dp))
    Column{
        Title("FreeFit",21)
        Text("A S C E N T",fontSize=8.sp,lineHeight=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.5.sp,color=ink)
    }
 }
}
@Composable fun Headline(label:String,size:Int){
 Text(buildAnnotatedString{append(label);withStyle(SpanStyle(color=mint)){append(".")}},fontSize=size.sp,lineHeight=(size*.96f).sp,letterSpacing=(-size*.06f).sp,fontWeight=FontWeight.Black,color=ink)
}
@Composable fun Banner(name:String,art:Int,sub:String="",back:(()->Unit)?=null){
 BoxWithConstraints(Modifier.fillMaxWidth().heightIn(min=154.dp)){
    val w=maxWidth
    Box(Modifier.align(Alignment.BottomEnd).width(w*.53f).height(170.dp)){
        Image(painterResource(art),null,Modifier.fillMaxSize(),contentScale=ContentScale.FillBounds)
        Canvas(Modifier.fillMaxSize()){
            val edge=if(art==R.drawable.train || art==R.drawable.hiit).34f else if(art==R.drawable.skill || art==R.drawable.change).20f else .08f
            drawRect(Brush.horizontalGradient(0f to paper,edge to paper,(edge+.13f) to Color.Transparent))
            drawRect(Brush.verticalGradient(0f to paper,.06f to Color.Transparent,.86f to Color.Transparent,1f to paper))
        }
    }
    Column(Modifier.padding(start=18.dp,top=12.dp,bottom=16.dp).fillMaxWidth(.68f)){
        Row(verticalAlignment=Alignment.CenterVertically){
            if(back!=null)IconButton(back,Modifier.size(40.dp)){Icon(Icons.Rounded.ArrowBack,"Back")}
            Brand()
        }
        Spacer(Modifier.height(25.dp))
        Headline(name,if(name.lines().maxOf{it.length}>9)30 else if(w<365.dp)34 else 39)
        if(sub!=""){Spacer(Modifier.height(6.dp));Note(sub)}
    }
 }
}
@Composable fun HomeArt(day:LocalDate,plan:String,level:Int,xp:Int,quiet:Boolean,start:()->Unit,profile:()->Unit){
 BoxWithConstraints(Modifier.fillMaxWidth().clipToBounds()){
    val w=maxWidth
    val h=w*.88f
    val show=remember{Animatable(if(quiet)1f else 0f)}
    LaunchedEffect(Unit){show.animateTo(1f,tween(850))}
    Box(Modifier.fillMaxWidth().height(h).background(Brush.horizontalGradient(listOf(paper,Color(0xffc4d4e2))))){
        Image(painterResource(R.drawable.cloud),null,Modifier.fillMaxWidth().height(w*.17f).align(Alignment.BottomStart),contentScale=ContentScale.FillBounds)
        Box(Modifier.fillMaxSize().graphicsLayer{translationX=(1-show.value)*size.width*.05f;alpha=show.value}){
            Image(painterResource(R.drawable.sky),null,Modifier.offset(x=w*.37f).width(w*.443f).height(w*.102f),contentScale=ContentScale.FillBounds)
            Image(painterResource(R.drawable.runner),null,Modifier.offset(x=w*.37f,y=w*.101f).width(w*.63f).height(w*.644f),contentScale=ContentScale.FillBounds)
        }
        Canvas(Modifier.fillMaxSize()){
            drawRect(Brush.horizontalGradient(0f to paper,.36f to paper,.44f to Color.Transparent))
            drawRect(Brush.verticalGradient(0f to Color.Transparent,.69f to Color.Transparent,.91f to paper,1f to paper))
        }
    }
    Column(Modifier.fillMaxWidth().padding(horizontal=17.dp,vertical=12.dp)){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
            Brand()
            Box(Modifier.size(39.dp).clip(CircleShape).background(panel).clickable(onClick=profile),contentAlignment=Alignment.Center){Title("JP",15)}
        }
        Spacer(Modifier.height(w*.115f))
        Tag("●  "+day.format(DateTimeFormatter.ofPattern("EEE  dd  MMM",Locale.ENGLISH)),ink)
        Spacer(Modifier.height(10.dp))
        Headline(plan.replace(" ","\n"),if(plan=="Recovery" || plan=="Home Workout")30 else if(w<360.dp)36 else 44)
        Spacer(Modifier.height(6.dp))
        Note(if(plan=="Recovery")"Rest day" else "Today’s session")
        Note(if(plan=="Home Workout")"No equipment" else if(plan=="Recovery")"Take it easy" else if(plan=="Lower Body")"50 min   /   4 moves" else "45 min   /   5 moves")
        Spacer(Modifier.height(w*.073f))
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
            Action(if(plan=="Recovery")"Log rest   ↗" else "Start session   ↗",go=start)
            Column(Modifier.width(93.dp).clickable(onClick=profile),verticalArrangement=Arrangement.spacedBy(6.dp)){
                Tag("LV $level  /  ${xp%200/2}%",ink)
                Meter(xp%200/200f)
            }
        }
    }
 }
}
fun planFor(day:LocalDate)=when(day.dayOfWeek.value){1,4->"Upper Body";2,5->"Lower Body";else->"Recovery"}
@Composable fun Week(day:LocalDate,selected:LocalDate,select:(LocalDate)->Unit){
 val start=day.with(DayOfWeek.MONDAY)
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
    repeat(7){i->
        val date=start.plusDays(i.toLong())
        val on=selected==date
        Column(Modifier.weight(1f).clickable{select(date)},horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)){
            Note(date.dayOfWeek.name.take(1))
            Box(Modifier.size(36.dp).background(if(on)ink else paper,CircleShape).border(if(date==day)2.dp else 1.dp,if(date==day)mint else line,CircleShape),contentAlignment=Alignment.Center){
                Title(date.dayOfMonth.toString(),15,if(on)Color.White else ink)
            }
        }
    }
 }
}
@Composable fun Spark(values:List<Long>,bars:Boolean){
 val t=remember{Animatable(0f)}
 LaunchedEffect(values){t.animateTo(1f,tween(750))}
 Canvas(Modifier.fillMaxWidth().height(38.dp).padding(3.dp)){
    val peak=maxOf(1L,values.maxOrNull()?:1L)
    val dx=size.width/values.size
    val points=values.mapIndexed{i,n->Offset((i+.5f)*dx,size.height*(1f-t.value*n/peak))}
    if(bars)points.forEachIndexed{i,p->drawLine(if(values[i]>0)mint else line,Offset(p.x,size.height),Offset(p.x,p.y.coerceAtMost(size.height-3f)),dx*.53f)}
    else{
        val path=Path().apply{moveTo(points.first().x,points.first().y);points.drop(1).forEach{lineTo(it.x,it.y)}}
        drawPath(path,ink,style=Stroke(2.dp.toPx()))
        drawCircle(ink,3.dp.toPx(),points.last())
    }
 }
}
@Composable fun Choice(label:String,sub:String="",art:Int=0,selected:Boolean=false,tap:()->Unit){
 Row(Modifier.fillMaxWidth().clip(round).background(if(selected)peach else panel).border(1.dp,if(selected)mint else line,round).clickable(onClick=tap).padding(10.dp),verticalAlignment=Alignment.CenterVertically){
    if(art!=0){Image(painterResource(art),null,Modifier.size(77.dp,55.dp).clip(RoundedCornerShape(9.dp)),contentScale=ContentScale.Crop);Spacer(Modifier.width(12.dp))}
    Column(Modifier.weight(1f)){Title(label,18);if(sub!="")Note(sub)}
    Icon(Icons.Rounded.ChevronRight,null,tint=if(selected)mint else ink)
 }
}
@Composable fun Segments(items:List<String>,index:Int,go:(Int)->Unit){
 Row(Modifier.fillMaxWidth().border(1.dp,line,CircleShape).padding(3.dp)){
    items.forEachIndexed{i,s->
        Box(Modifier.weight(1f).clip(CircleShape).background(if(i==index)ink else Color.Transparent).clickable{go(i)}.padding(vertical=10.dp),contentAlignment=Alignment.Center){
            Text(s,fontSize=13.sp,fontWeight=FontWeight.Bold,color=if(i==index)Color.White else ink)
        }
    }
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
 var screen by rememberSaveable{mutableIntStateOf(0)}
 val ticking=(screen==4 && interval>0 && now-interval<240000) || ((screen==3 || (screen==0 && tab==2)) && fast>0)
 LaunchedEffect(ticking,tab,screen){while(true){now=System.currentTimeMillis();delay(if(ticking) 500L else 30000L)}}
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
    Box(Modifier.fillMaxSize().background(paper).systemBarsPadding().padding(24.dp),contentAlignment=Alignment.Center){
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

 var selected by rememberSaveable(day.toString()){mutableStateOf(day.toString())}
 val chosen=LocalDate.parse(selected)
 var seed by rememberSaveable{mutableStateOf("")}
 var planChange by rememberSaveable(day.toString()){mutableStateOf(prefs.getString("plan$day","")?:"")}
 val plan=if(planChange.isEmpty())planFor(day) else planChange
 var routine by rememberSaveable{mutableStateOf(plan)}
 var calorieGoal by remember{mutableIntStateOf(prefs.getInt("target",0))}
 var water by remember(day){mutableIntStateOf(prefs.getInt("water$day",0))}
 var steps by remember(day){mutableIntStateOf(prefs.getInt("steps$day",0))}
 var edit by rememberSaveable{mutableStateOf("")}
 var filter by rememberSaveable{mutableIntStateOf(0)}
 var fastHours by remember{mutableIntStateOf(prefs.getInt("hours",12))}
 var servings by rememberSaveable{mutableIntStateOf(1)}
 var displayName by remember{mutableStateOf(prefs.getString("name","Adithiyaa JP")!!)}
 val top=when(screen){1,2,3,4,5,6,7,8,9,10,11,12,13,14->screen+10;else->tab}
 fun open(i:Int){screen=i;offset=0;trash=false}
 fun nav(i:Int){open(0);tab=i}
 fun entry(i:Int,s:String=""){seed=s;kind=i}
 fun start(p:String){
    routine=p
    if(p=="Recovery")entry(4) else open(1)
 }
 if(edit!=""){
    var value by rememberSaveable(edit){mutableStateOf(when(edit){"Steps"->steps.toString();"Name"->displayName;else->calorieGoal.toString()})}
    val n=value.toIntOrNull()
    AlertDialog(onDismissRequest={edit=""},title={Title(edit)},text={
        Column{
            if(edit=="Daily kcal target")Note("Set your own target. Use 0 to hide it.")
            OutlinedTextField(value,{value=it.take(if(edit=="Name")32 else 6)},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=if(edit=="Name")KeyboardType.Text else KeyboardType.Number))
        }
    },confirmButton={Button({
        when(edit){
            "Steps"->{steps=n!!;prefs.edit().putInt("steps$day",steps).apply()}
            "Name"->{displayName=value.trim();prefs.edit().putString("name",displayName).apply()}
            else->{calorieGoal=n!!;prefs.edit().putInt("target",calorieGoal).apply()}
        }
        edit=""
    },enabled=if(edit=="Name")value.isNotBlank() else n!=null && n>=0){Text("Save")}},dismissButton={TextButton({edit=""}){Text("Cancel")}})
 }
 BackHandler((tab!=0 || screen!=0) && kind<0){if(screen!=0)open(0) else nav(0)}
 Scaffold(containerColor=paper,bottomBar={
    Column(Modifier.background(paper).navigationBarsPadding()){
        Divider(color=line)
        Row(Modifier.fillMaxWidth().height(66.dp)){
            tabs.forEachIndexed{i,label->
                val active=tab==i
                val width by animateDpAsState(if(active)28.dp else 0.dp,label="nav")
                Column(Modifier.weight(1f).fillMaxHeight().clickable{nav(i)},horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
                    Icon(glyphs[i],label,tint=if(active)mint else ink,modifier=Modifier.size(25.dp))
                    Text(label,fontSize=12.sp,color=ink,fontWeight=if(active)FontWeight.Bold else FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.width(width).height(3.dp).background(mint,CircleShape))
                }
            }
        }
    }
 }){padding->
 Box(Modifier.fillMaxSize().padding(padding),contentAlignment=Alignment.TopCenter){
 androidx.compose.animation.AnimatedContent(top,transitionSpec={fadeIn()+slideInVertically{it/20} togetherWith fadeOut(tween(100))},label="pages"){page->
 Column(Modifier.widthIn(max=540.dp).fillMaxSize().verticalScroll(rememberScrollState())){
    val back={open(0)}
    when(page){
        0->HomeArt(day,plan,level,xp,quiet,{start(plan)},{nav(4)})
        1->Banner("Training\nplan",R.drawable.train,"Upper / Lower")
        2->Banner("Nutrition",R.drawable.food,"Today")
        3->Banner("Progress",R.drawable.progress,"Weight / Strength / Habits")
        4->Banner(classes[hero].replace(" ","\n"),R.drawable.warrior,"Rank ${rank(level)}  /  Level $level")
        11->Banner(routine.replace(" ","\n"),R.drawable.routine,"Log each set",back)
        12->Banner("AURA",R.drawable.ring,"Daily briefing",back)
        13->Banner("Fasting",R.drawable.fasting,"Optional timer",back)
        14->Banner("HIIT",R.drawable.hiit,"Interval training",back)
        15->Banner("Change\nplans",R.drawable.change,"Today only",back)
        16->Banner("Skill paths",R.drawable.skill,"Calisthenics",back)
        17->Banner("AURA\nkitchen",R.drawable.food,"Banana oat cookies",back)
        18->Banner("Quests",R.drawable.warrior,"Daily progress",back)
        19->Banner("Jump\nrope",R.drawable.rope,"Manual counter",back)
        20->Banner("Log food",R.drawable.food,"Editable estimates",back)
        21->Banner("Toolkit",R.drawable.kit,"Strength tools",back)
        22->Banner("Recovery",R.drawable.recovery,"Check in",back)
        23->Banner("Share",R.drawable.routine,"Preview",back)
        24->Banner("Ascension",R.drawable.warrior,"Class path",back)
    }
    Column(Modifier.fillMaxWidth().padding(horizontal=17.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
    when(page){
      0->{
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
            Title(if(chosen==day)"Today" else chosen.dayOfWeek.name.lowercase().replaceFirstChar{it.uppercase()},27)
            Spacer(Modifier.weight(1f))
            TextButton({nav(1)}){Icon(Icons.Outlined.CalendarMonth,null,Modifier.size(18.dp),tint=ink);Text("  This week  ›",color=ink)}
        }
        Week(day,chosen){selected=it.toString()}
        if(chosen!=day)Choice(planFor(chosen),"Use this session today"){start(planFor(chosen))}
        Divider(color=line)
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),horizontalArrangement=Arrangement.spacedBy(15.dp)){
            listOf("Steps","Energy").forEachIndexed{i,s->
                if(i==1)Box(Modifier.width(1.dp).fillMaxHeight().background(line))
                Column(Modifier.weight(1f).clickable{if(i==0)edit="Steps" else nav(2)},verticalArrangement=Arrangement.spacedBy(5.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Icon(if(i==0)Icons.Outlined.DirectionsWalk else Icons.Outlined.LocalFireDepartment,null,Modifier.size(20.dp))
                        Text("  $s",fontWeight=FontWeight.Medium)
                    }
                    Title(if(i==0)"%,d".format(steps) else "%,d".format(kcal)+" kcal",24)
                    val values=if(i==0)(6 downTo 0).map{prefs.getInt("steps${day.minusDays(it.toLong())}",0).toLong()} else snap.energy
                    Spark(values,i==0)
                    Note(if(i==0)"Tap to enter" else "Food logged")
                }
            }
        }
        Choice("AURA briefing","View daily plan",R.drawable.aura){open(2)}
        Choice("Daily quests","${snap.done.count{it}} of 3 complete"){open(8)}
      }
      1->{
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
            Title("This week");Tag("Week ${day.get(java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR)}")
        }
        repeat(7){i->
            val d=day.with(DayOfWeek.MONDAY).plusDays(i.toLong())
            val p=if(d==day)plan else planFor(d)
            Row(Modifier.fillMaxWidth().clip(round).background(if(d==day)peach else panel).border(1.dp,if(d==day)mint else line,round).clickable{start(p)}.padding(12.dp),verticalAlignment=Alignment.CenterVertically){
                Column(Modifier.width(49.dp)){Note(d.dayOfWeek.name.take(3));Title(d.dayOfMonth.toString(),18)}
                Icon(if(p=="Recovery")Icons.Outlined.Spa else Icons.Outlined.FitnessCenter,null,Modifier.size(26.dp))
                Spacer(Modifier.width(14.dp));Column(Modifier.weight(1f)){Title(p,18);Note(if(p=="Recovery")"Rest day" else if(p=="Lower Body")"50 min" else "45 min")}
                Icon(Icons.Rounded.ChevronRight,null)
            }
        }
        Action("Start today’s session   ↗",Modifier.fillMaxWidth()){start(plan)}
        Choice("Change plans","Switch today’s session"){open(5)}
        Choice("Skill paths","Bodyweight training",R.drawable.pull){open(6)}
        Choice("Jump rope","Count jumps",R.drawable.rope){open(9)}
        Choice("HIIT intervals","Work and recover",R.drawable.hiit){open(4)}
        Choice("Recovery","Daily check-in",R.drawable.recovery){open(12)}
        Title("Quick log",20)
        modes.take(5).forEachIndexed{i,s->Choice(s){entry(i)}}
      }
      2->{
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(20.dp)){
            val f=if(calorieGoal>0)kcal.toFloat()/calorieGoal else 0f
            val value by animateFloatAsState(f.coerceIn(0f,1f),tween(800),label="calories")
            Box(Modifier.size(130.dp).clickable{edit="Daily kcal target"},contentAlignment=Alignment.Center){
                Canvas(Modifier.fillMaxSize().padding(8.dp)){
                    repeat(24){drawArc(if(it<value*24)mint else peach,-90+15f*it,14f,false,style=Stroke(12.dp.toPx()))}
                }
                Column(horizontalAlignment=Alignment.CenterHorizontally){
                    Title(if(calorieGoal>0)maxOf(0L,calorieGoal-kcal).toString() else "+",26)
                    Note(if(calorieGoal>0)"kcal left" else "Set target")
                }
            }
            Column(Modifier.weight(1f).clickable{edit="Daily kcal target"}){
                Title("$kcal",32);Note(if(calorieGoal>0)"of $calorieGoal kcal" else "kcal logged")
                Spacer(Modifier.height(10.dp));Meter(f);Spacer(Modifier.height(10.dp));Title("$protein g protein",17)
            }
        }
        Tile{
            Row(verticalAlignment=Alignment.CenterVertically){
                Icon(Icons.Outlined.WaterDrop,null)
                Text("  Water   ${water/1000.0} L",Modifier.weight(1f),fontWeight=FontWeight.Bold)
                listOf(-250,250).forEach{n->IconButton({water=(water+n).coerceAtLeast(0);prefs.edit().putInt("water$day",water).apply()}){Title(if(n<0)"−" else "+")}}
            }
            Note("Adjust by 250 ml")
        }
        Action("Log food   +",Modifier.fillMaxWidth()){open(10)}
        Choice("Fasting",if(fast==0L)"Optional timer" else clock(now-fast),R.drawable.fasting){open(3)}
        Choice("AURA kitchen","Banana oat cookies",R.drawable.cookie){open(7)}
      }
      3->{
        Segments(listOf("Weight","Strength","Habits"),filter){filter=it}
        when(filter){
            0->{Chart(weights);Action("Add weigh-in   +",Modifier.fillMaxWidth()){entry(6)}}
            1->{
                Title("Best loads",23)
                if(snap.lifts.isEmpty())Note("Log a weighted set to see your strongest lifts.")
                snap.lifts.forEach{(n,v)->Choice(n,"$v kg • highest logged load"){entry(0,n)}}
                Action("Log a set"){entry(0)}
            }
            else->{
                Tile{
                    Title("${snap.habits.count{it}} / 28 days")
                    Note("Days with any journal entry")
                    snap.habits.chunked(7).forEach{week->Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){
                        week.forEach{Box(Modifier.weight(1f).height(22.dp).background(if(it)mint else line,RoundedCornerShape(5.dp)))}
                    }}
                }
                Choice("Recovery","Record how you feel",R.drawable.recovery){open(12)}
            }
        }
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
        Row(Modifier.fillMaxWidth().clickable{edit="Name"},verticalAlignment=Alignment.CenterVertically){
            Image(painterResource(R.drawable.medal),null,Modifier.size(57.dp))
            Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Title(displayName,26);Note("LV $level  ·  ${classes[hero]}")};Icon(Icons.Outlined.Edit,"Edit name")
        }
        Title("${xp%200} / 200 XP",19);Meter(xp%200/200f)
        Tile{
            Title("Daily quests",20)
            listOf("Train or recover","Log meals","Weigh in").forEachIndexed{i,label->
                Row(Modifier.fillMaxWidth().clickable{when(i){0->nav(1);1->entry(5);else->entry(6)}}.padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically){
                    Icon(if(snap.done[i])Icons.Rounded.CheckCircle else Icons.Outlined.RadioButtonUnchecked,null,tint=if(snap.done[i])mint else muted)
                    Text("  $label",Modifier.weight(1f));Tag("+${listOf(60,30,10)[i]} XP")
                }
            }
        }
        Choice("Class path","$xp lifetime XP",R.drawable.ascent){open(14)}
        Choice("Toolkit","One-rep estimate & plates",R.drawable.kit){open(11)}
        Choice("Share progress","Preview a summary",R.drawable.crew){open(13)}
        Tile{
            Row(verticalAlignment=Alignment.CenterVertically){
                Text("Reduce hero animation",Modifier.weight(1f));Switch(quiet,{quiet=it;prefs.edit().putBoolean("quiet",it).apply()})
            }
            Note("Offline mode • Journal backups are in Progress.")
        }
      }
      11->{
        val lower=routine=="Lower Body"
        val home=routine=="Home Workout"
        val moves=when{
            lower->listOf("Squat","Romanian deadlift","Split squat","Calf raise")
            home->listOf("Push-up","Bodyweight squat","Glute bridge","Reverse lunge","Pike push-up")
            else->listOf("Bench press","Incline press","Shoulder press","Lateral raise","Triceps pushdown")
        }
        val thumbs=listOf(R.drawable.bench,R.drawable.incline,R.drawable.shoulder,R.drawable.raise,R.drawable.triceps)
        Title("Exercises",24)
        moves.forEachIndexed{i,s->
            Choice(s,if(home)"Bodyweight" else listOf("4 × 8","3 × 10","3 × 8","3 × 12","3 × 12")[i],
                if(lower)0 else if(home)if(i==0)R.drawable.pushup else 0 else thumbs[i]){entry(if(home)1 else 0,s)}
        }
        Action("Add exercise   +",Modifier.fillMaxWidth()){entry(if(home)1 else 0)}
        Choice("Change plans","Adjust today’s session"){open(5)}
        Action("Finish session",Modifier.fillMaxWidth()){nav(1)}
      }
      12->{
        Title("Today’s plan")
        Choice(plan,if(plan=="Recovery")"Recovery day" else "Open your exercises",R.drawable.train){start(plan)}
        Tile{
            Title(if(snap.done[0])"Training or rest logged" else "Ready when you are",19)
            Note("You’ve completed ${snap.done.count{it}} of 3 daily quests. Your food log shows $kcal kcal and $protein g of protein.")
            Note("This offline briefing uses your journal.")
        }
        Choice("Change plans","Choose a different session",R.drawable.change){open(5)}
      }
      13->{
        Segments(listOf("12:12","14:10","16:8"),(fastHours-12)/2){fastHours=12+it*2;prefs.edit().putInt("hours",fastHours).apply()}
        Title(if(fast==0L)"00:00:00" else clock(now-fast),40)
        Note("Elapsed  ·  $fastHours h window")
        Meter(if(fast==0L)0f else (now-fast)/(3600000f*fastHours))
        Action(if(fast==0L)"Start timer" else "End fast",Modifier.fillMaxWidth()){
            fast=if(fast==0L) System.currentTimeMillis() else 0L
            prefs.edit().putLong("fast",fast).apply()
        }
        Note("Optional timer. End it whenever you want. Fasting doesn’t affect XP.")
      }
      14->Intervals(now,interval,{interval=it;prefs.edit().putLong("interval",it).apply()}){entry(3)}
      15->{
        Title("What changed?")
        listOf("Upper Body","Lower Body","Home Workout","Recovery").forEachIndexed{i,p->
            Choice(if(i==2)"Home workout" else p,listOf("Gym • 45 min","Gym • 50 min","No equipment","Skip without penalty")[i],selected=plan==p){
                planChange=p;prefs.edit().putString("plan$day",p).apply();nav(0)
            }
        }
      }
      16->{
        var path by rememberSaveable{mutableIntStateOf(1)}
        Segments(listOf("Push","Pull","Core","Legs"),path){path=it}
        val stages=listOf(listOf("Wall push-up","Incline push-up","Push-up","Diamond push-up"),listOf("Scapular pull-up","Assisted pull-up","Pull-up","Chest-to-bar","Muscle-up"),listOf("Dead bug","Knee raise","Leg raise"),listOf("Chair squat","Squat","Split squat","Pistol squat"))
        Image(painterResource(if(path==1)R.drawable.pull else R.drawable.pushup),null,Modifier.fillMaxWidth().height(154.dp).clip(round),contentScale=ContentScale.Crop)
        stages[path].forEachIndexed{i,m->Choice(m,"Stage ${i+1}  ·  Log reps"){entry(1,m)}}
      }
      17->{
        Image(painterResource(R.drawable.cookie),null,Modifier.fillMaxWidth().aspectRatio(2f).clip(round),contentScale=ContentScale.Crop)
        Title("Banana oat cookies")
        Row(verticalAlignment=Alignment.CenterVertically){
            Text("${6*servings} cookies",Modifier.weight(1f));IconButton({servings=maxOf(1,servings-1)}){Title("−")};Title("$servings×",19);IconButton({servings=minOf(12,servings+1)}){Title("+")}
        }
        Tile{
            Title("Ingredients",19)
            Text("Banana    ${100*servings} g\nOats    ${60*servings} g\nPeanut butter    ${15*servings} g\nCinnamon to taste",lineHeight=26.sp)
            Note("Mash, mix and shape. Bake at 180°C for 15–20 minutes.")
        }
        Action("Log one cookie",Modifier.fillMaxWidth()){entry(7)}
      }
      18->{
        Title("Today   ${snap.done.count{it}} / 3")
        listOf("Train or recover","Log meals","Weigh in").forEachIndexed{i,s->
            Choice(s,if(snap.done[i])"Completed" else "+${listOf(60,30,10)[i]} XP",selected=snap.done[i]){when(i){0->nav(1);1->nav(2);else->entry(6)}}
        }
        Image(painterResource(R.drawable.boss),null,Modifier.fillMaxWidth().aspectRatio(2.45f).clip(round),contentScale=ContentScale.Crop)
        Title("Iron Golem")
        val days=snap.habits.count{it}
        Note("Log on 14 days in a rolling 28-day window. $days days logged.")
        Meter(days/14f)
      }
      19->{
        var jumps by rememberSaveable{mutableIntStateOf(0)}
        Title("$jumps jumps",36)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            listOf(-1,1,10,100).forEach{n->Action(if(n>0)"+$n" else "−1",Modifier.weight(1f)){jumps=(jumps+n).coerceIn(0,99999)}}
        }
        if(jumps>0)Action("Review jumps",Modifier.fillMaxWidth()){entry(2,jumps.toString())}
        Action("Enter manually"){entry(2)}
      }
      20->{
        var search by rememberSaveable{mutableStateOf("")}
        OutlinedTextField(search,{search=it},Modifier.fillMaxWidth(),placeholder={Text("Search Indian foods")},singleLine=true,shape=round)
        Note("Serving estimates from the mockups. Adjust before saving.")
        listOf("Masala dosa","Chicken biryani","Dal & rice","Idli & sambar","Lemon rice","Egg curry","Banana oat cookie").forEachIndexed{i,s->
            if(s.contains(search,true))Choice(s,if(i<3)"${listOf(420,740,480)[i]} kcal • estimate" else "Enter portion values",listOf(R.drawable.dosa,R.drawable.biryani,R.drawable.rice,R.drawable.idli,R.drawable.lemon,R.drawable.egg,R.drawable.cookie)[i]){entry(if(i==6)7 else 5,s)}
        }
        Action("Manual entry",Modifier.fillMaxWidth()){entry(5)}
      }
      21->{
        var kg by rememberSaveable{mutableStateOf("")}
        var reps by rememberSaveable{mutableStateOf("")}
        OutlinedTextField(kg,{kg=it.take(6)},label={Text("Total load (kg)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal))
        OutlinedTextField(reps,{reps=it.take(2)},label={Text("Reps (1–10)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))
        val load=kg.toDoubleOrNull()?:0.0
        val count=reps.toIntOrNull()?:0
        if(load in 0.1..2000.0 && count in 1..10){
            Title("%.1f kg".format(if(count==1)load else load*(1+count/30.0)))
            Note("Estimated one-rep maximum")
            if(load>=20)Note("With a 20 kg bar, load ${(load-20)/2} kg on each side.")
        }
      }
      22->{
        listOf("Mood","Stress","Soreness").forEach{s->
            var v by remember(day){mutableIntStateOf(prefs.getInt("$day$s",0))}
            Tile{Title("$s    $v / 10",18);Slider(v.toFloat(),{v=it.roundToInt()},valueRange=0f..10f,steps=9,onValueChangeFinished={prefs.edit().putInt("$day$s",v).apply()})}
        }
        Action("Log rest day",Modifier.fillMaxWidth()){entry(4)}
      }
      23->{
        val copy="FreeFit Ascent • $day\n$plan • Level $level\n${snap.done.count{it}} of 3 daily quests completed"
        Image(painterResource(R.drawable.crew),null,Modifier.fillMaxWidth().aspectRatio(1.9f).clip(round))
        Text(copy,lineHeight=25.sp)
        Action("Share text",Modifier.fillMaxWidth()){
            context.startActivity(android.content.Intent.createChooser(android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain").putExtra(android.content.Intent.EXTRA_TEXT,copy),null))
        }
      }
      24->{
        Image(painterResource(R.drawable.ascent),null,Modifier.fillMaxWidth().aspectRatio(2.1f).clip(round))
        Title("Choose your class")
        classes.forEachIndexed{i,s->Choice(s,selected=hero==i){hero=i;prefs.edit().putInt("class",i).apply()}}
        Tile{
            Title("$xp lifetime XP")
            Note("Earn up to 100 XP per day. Every 200 XP adds a level. Class changes are cosmetic.")
            listOf(1,10,20,30,45,60,75,100,150,200).forEach{Tag("${rank(it)}    ·    Level $it",if(level>=it) lilac else muted)}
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
                    else IconButton({runJob{store.hide(id,true);"Moved to Progress · Recycle bin"}}){Icon(Icons.Rounded.DeleteOutline,"Move to bin",tint=muted)}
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
 }
 AnimatedVisibility(message.isNotEmpty(),Modifier.align(Alignment.BottomCenter).padding(12.dp),enter=scaleIn()+fadeIn(),exit=fadeOut()){
    Text(message,Modifier.background(mint,CircleShape).padding(16.dp),color=ink,fontWeight=FontWeight.Bold)
 }
 }
 }
 if(kind>=0)Entry(kind,seed,{kind=-1}){l->
    runJob{
        val before=store.summary(l.day,0,0).xp
        store.save(l)
        val after=store.summary(l.day,0,0).xp
        when{after/200>before/200->"Level up!  LV ${after/200+1}";after>before->"Quest complete   +${after-before} XP";else->"Saved to your log"}
    }
 }
 if(busy)AlertDialog(onDismissRequest={},confirmButton={},text={Row(verticalAlignment=Alignment.CenterVertically){CircularProgressIndicator();Spacer(Modifier.width(16.dp));Note("Updating journal…")}})
}

@Composable fun Entry(kind:Int,seed:String,close:()->Unit,save:(Log)->Unit){
 val k=kind.coerceAtMost(6).let{if(kind==7)5 else it}
 var name by rememberSaveable{mutableStateOf(when(kind){7->"Banana oat cookie";0,1,5->seed;else->modes[k]})}
 var a by rememberSaveable{mutableStateOf(when(kind){7->"68";1->"0";else->mapOf("Masala dosa" to "420","Chicken biryani" to "740","Dal & rice" to "480")[seed]?:""})}
 var b by rememberSaveable{mutableStateOf(if(kind==7)"2" else if(kind==2)seed else "")}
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
                drawCircle(ink.copy(.1f),style=Stroke(6.dp.toPx()))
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
            for(i in 0..4)drawLine(ink.copy(.1f),Offset(0f,i*size.height/4),Offset(size.width,i*size.height/4))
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


