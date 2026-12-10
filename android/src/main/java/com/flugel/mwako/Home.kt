@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
package com.flugel.mwako

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

internal val amber = Color(0xffffbf63)
private val ink = Color(0xff202020)
internal val palette = darkColorScheme(primary=amber, onPrimary=Color.Black, secondary=amber,
    background=Color.Black, surface=Color.Black, surfaceContainerHigh=ink,
    onSurface=Color(0xfff3f2ef), onSurfaceVariant=Color(0xffc5c2bc))
private val sans = FontFamily(Font(R.font.google_sans))
private val base = Typography()
internal val type = Typography(bodyLarge=base.bodyLarge.copy(fontFamily=sans), bodyMedium=base.bodyMedium.copy(fontFamily=sans),
    titleMedium=base.titleMedium.copy(fontFamily=sans),titleLarge=base.titleLarge.copy(fontFamily=FontFamily(Font(R.font.google_sans,weight=androidx.compose.ui.text.font.FontWeight.SemiBold,variationSettings=androidx.compose.ui.text.font.FontVariation.Settings(androidx.compose.ui.text.font.FontVariation.weight(600)))),fontWeight=androidx.compose.ui.text.font.FontWeight.SemiBold),
    headlineSmall=base.headlineSmall.copy(fontFamily=sans),labelLarge=base.labelLarge.copy(fontFamily=sans))

class Home : ComponentActivity() {
    private val prefs by lazy { getSharedPreferences("settings",0) }
    private var torch: Torch? = null
    private var light by mutableStateOf<Boolean?>(null)
    private var enabled by mutableStateOf(false)
    private var language by mutableStateOf("system")
    private var practice:Motion?=null
    private var hits by mutableIntStateOf(0)
    private val versionName by lazy { try { packageManager.getPackageInfo(packageName,0).versionName ?: "" } catch (e: Exception) { "" } }
    private fun askNotifications(){ if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),7) }
    override fun attachBaseContext(base:android.content.Context) = super.attachBaseContext(AppLanguage.wrap(base))
    private fun service(){val i=Intent(this,Listening::class.java);if(enabled && practice==null)startForegroundService(i) else stopService(i)}
    override fun onStart(){super.onStart();enabled=prefs.getBoolean("enabled",false);torch=Torch(this){light=torch?.on};service()}
    override fun onStop(){practice?.close();practice=null;torch?.close();torch=null;light=null;if(!prefs.getBoolean("background",true))stopService(Intent(this,Listening::class.java));super.onStop()}
    override fun onCreate(state:Bundle?){super.onCreate(state);enableEdgeToEdge();language=prefs.getString("language","system")?:"system";setContent { MaterialTheme(colorScheme=palette,typography=type){ Screen() } }}

    @Composable private fun Screen(){
        var settings by rememberSaveable { mutableStateOf(false) };var dialog by rememberSaveable { mutableStateOf("") }
        var bg by remember {mutableStateOf(prefs.getBoolean("background",true))}; var count by remember{mutableIntStateOf(prefs.getInt("count",2))};var sense by remember{mutableFloatStateOf(prefs.getInt("sensitivity",6).toFloat())}
        var detail by rememberSaveable { mutableStateOf("") }
        var developer by remember { mutableStateOf(prefs.getBoolean("developer",false)) }
        var taps by remember(detail) { mutableIntStateOf(0) }
        val back = { if(detail.isNotEmpty()) detail="" else settings=false }
        val preview = remember { Animatable(0f) }
        var edge by remember { mutableIntStateOf(1) }
        val scope = rememberCoroutineScope()
        // Training stops with the activity (onStop); drop its dialog so it never shows a dead detector.
        DisposableEffect(Unit){val watch=androidx.lifecycle.LifecycleEventObserver{_,event->if(event==androidx.lifecycle.Lifecycle.Event.ON_START&&practice==null&&(dialog=="train"||dialog=="absent"))dialog=""};lifecycle.addObserver(watch);onDispose{lifecycle.removeObserver(watch)}}
        PredictiveBackHandler(settings && dialog.isEmpty()) { events ->
            try {
                events.collect { event ->
                    edge = if (event.swipeEdge == 0) 1 else -1
                    preview.snapTo(event.progress)
                }
                back()
                preview.snapTo(0f)
            } catch (cancelled: CancellationException) {
                scope.launch { preview.animateTo(0f, tween(140)) }
                throw cancelled
            }
        }
        val destination = if (!settings) "home" else detail.ifEmpty { "settings" }
        AnimatedContent(destination, modifier=Modifier.fillMaxSize().background(Color.Black).graphicsLayer {
            translationX = edge * 24.dp.toPx() * preview.value
            scaleX = 1f - .035f * preview.value
            scaleY = scaleX
        },transitionSpec={
            val forward = targetState != "home" && (initialState == "home" || targetState != "settings")
            val offset = if (forward) 1 else -1
            (fadeIn(tween(180)) + slideInHorizontally(tween(220)){ offset * it / 24 }) togetherWith
                (fadeOut(tween(100)) + slideOutHorizontally(tween(160)){ -offset * it / 32 })
        },label="Navigation") { route ->
        Column(Modifier.fillMaxSize().safeDrawingPadding(),horizontalAlignment=Alignment.CenterHorizontally){Column(Modifier.widthIn(max=520.dp).fillMaxSize().padding(horizontal=20.dp)){
            Row(Modifier.fillMaxWidth().height(60.dp),verticalAlignment=Alignment.CenterVertically){
                if(route!="home")IconButton(back){Icon(painterResource(R.drawable.sym_arrow_back),getString(R.string.back),tint=Color.White)}
                Text(when(route){"about"->getString(R.string.about);"dev"->getString(R.string.dev);"settings"->getString(R.string.settings);else->"Mwako"},Modifier.weight(1f),style=MaterialTheme.typography.titleLarge,color=Color.White)
                if(route=="home")IconButton({settings=true}){Icon(painterResource(R.drawable.sym_settings),getString(R.string.settings),tint=Color.White)}
            }
            if(route=="home"){
                Column(Modifier.fillMaxWidth().weight(1f),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
                    val fill by animateColorAsState(if(light==true)amber else ink,label="torch")
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val size by animateFloatAsState(if(pressed) .96f else 1f,tween(if(pressed) 90 else 160),label="Torch press")
                    FilledIconButton(onClick={torch?.toggle()},enabled=light!=null,interactionSource=interaction,modifier=Modifier.size(96.dp).graphicsLayer { scaleX=size;scaleY=size },colors=IconButtonDefaults.filledIconButtonColors(containerColor=fill,disabledContainerColor=ink)){
                        Icon(painterResource(R.drawable.sym_flashlight_on),getString(R.string.toggle),Modifier.size(40.dp),tint=if(light==true)Color.Black else Color.LightGray)}
                    Spacer(Modifier.height(14.dp));Text(when(light){true->getString(R.string.on_light);false->getString(R.string.off_light);null->getString(R.string.no_flash)},color=if(light==true)amber else palette.onSurfaceVariant)
                }
                Setting(getString(R.string.recognition),R.drawable.sym_gesture){Switch(enabled,{enabled=it;prefs.edit().putBoolean("enabled",it).apply();if(it)askNotifications();service()})};Spacer(Modifier.height(20.dp))
            }else if(route=="about") Column(Modifier.verticalScroll(rememberScrollState())) {
                Icon(painterResource(R.drawable.flame),null,Modifier.size(88.dp),tint=amber)
                Text("Mwako",style=type.titleLarge,color=Color.White)
                Text(getString(R.string.description),Modifier.padding(vertical=12.dp),color=palette.onSurfaceVariant)
                Setting(getString(R.string.developer)){Text("Flügel",color=palette.onSurface)}
                Choice(getString(R.string.version),versionName){
                    if(!developer && ++taps==7){developer=true;prefs.edit().putBoolean("developer",true).apply();android.widget.Toast.makeText(this@Home,getString(R.string.enabled),0).show()}
                }
                Choice("flugel.dev/Mwako",icon=R.drawable.sym_language){taps=0;try{startActivity(Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://flugel.dev/Mwako")))}catch(e:android.content.ActivityNotFoundException){android.widget.Toast.makeText(this@Home,getString(R.string.browser),0).show()}}
            }else if(route=="dev") Column {
                Setting(getString(R.string.dev)){Switch(true,{developer=false;prefs.edit().putBoolean("developer",false).apply();detail=""})}
                Choice(getString(R.string.diagnostics),icon=R.drawable.sym_sensors){startActivity(Intent(this@Home,Lab::class.java))}
            }else Column(Modifier.verticalScroll(rememberScrollState())){
                Section(getString(R.string.gestures));Setting(getString(R.string.background)){Switch(bg,{bg=it;prefs.edit().putBoolean("background",it).apply()})}
                Choice(getString(R.string.strokes_per),count.toString(),R.drawable.sym_repeat){dialog="count"}
                Setting(getString(R.string.sensitivity)){Text("${sense.roundToInt()}/10",color=palette.onSurfaceVariant)}
                Slider(value=sense,onValueChange={sense=it},valueRange=0f..10f,steps=9,onValueChangeFinished={prefs.edit().putInt("sensitivity",sense.roundToInt()).apply()})
                Choice(getString(R.string.calibrate),icon=R.drawable.sym_gesture){hits=0;stopService(Intent(this@Home,Listening::class.java));practice=Motion(this@Home){hits++};dialog=if(practice!!.start())"train" else "absent"}
                Section(getString(R.string.system));Choice(getString(R.string.battery),icon=R.drawable.sym_battery_saver){startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))}
                if(developer) Choice(getString(R.string.dev),icon=R.drawable.sym_developer_mode){detail="dev"}
                Choice(getString(R.string.language_name),AppLanguage.names[language] ?: getString(R.string.system),R.drawable.sym_language){dialog="language"}
                Section(getString(R.string.about_section));Choice(getString(R.string.about),icon=R.drawable.sym_info){detail="about"}
            }
        }}}
        val close={if(dialog=="train"||dialog=="absent"){practice?.close();practice=null;service()};dialog=""}
        if(dialog.isNotEmpty())AlertDialog(onDismissRequest=close,title={Text(when(dialog){"count"->getString(R.string.strokes_per);"language"->getString(R.string.language_name);"about"->"Mwako";else->getString(R.string.training)})},text={Column{when(dialog){
            "count"->listOf(2,3).forEach{n->Choice("$n",if(count==n)"✓" else ""){count=n;prefs.edit().putInt("count",n).apply();close()}}
            "language"->Column(Modifier.verticalScroll(rememberScrollState())){(mapOf("system" to getString(R.string.system_default)) + AppLanguage.names).forEach{(id,title)->Choice(title,if(id==language)"✓" else ""){language=id;prefs.edit().putString("language",id).apply();close();recreate()}}}
            "absent"->Text(getString(R.string.no_accel));else->{Text(getString(R.string.train_hint,count));Text(getString(R.string.recognized,hits));Slider(sense,{sense=it;prefs.edit().putInt("sensitivity",it.roundToInt()).apply()},valueRange=0f..10f,steps=9)}
        }}},confirmButton={TextButton(close){Text(getString(R.string.done))}})
    }
}
@Composable private fun Section(label:String){Text(label,Modifier.padding(top=16.dp,bottom=4.dp),color=amber,style=MaterialTheme.typography.labelLarge)}
@Composable private fun Setting(title:String,icon:Int?=null,end:@Composable ()->Unit){Row(Modifier.fillMaxWidth().heightIn(min=52.dp).semantics(mergeDescendants=true){},verticalAlignment=Alignment.CenterVertically){if(icon!=null){Icon(painterResource(icon),null,Modifier.size(22.dp),tint=palette.onSurfaceVariant);Spacer(Modifier.width(14.dp))};Text(title,Modifier.weight(1f),color=palette.onSurface);end()}}
@Composable internal fun Choice(title:String,value:String="",icon:Int?=null,click:()->Unit){
    Row(Modifier.fillMaxWidth().clickable(role=androidx.compose.ui.semantics.Role.Button,onClick=click).heightIn(min=52.dp),verticalAlignment=Alignment.CenterVertically){
        if(icon!=null){Icon(painterResource(icon),null,Modifier.size(22.dp),tint=palette.onSurfaceVariant);Spacer(Modifier.width(14.dp))}
        Text(title,Modifier.weight(1f),color=palette.onSurface);Text(value,color=palette.onSurfaceVariant)
    }
}
