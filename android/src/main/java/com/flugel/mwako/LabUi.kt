package com.flugel.mwako

import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import java.util.Locale

internal class LabUi(private val lab: Lab) {
    private var frame by mutableIntStateOf(0)
    private val colors=listOf(amber,Color(0xff8fd7bd),Color(0xff9cbffa))
    fun update(){frame++}
    fun install(){
        lab.enableEdgeToEdge()
        lab.setContent { MaterialTheme(colorScheme=palette,typography=type){ Surface(color=Color.Black){ Content() } } }
    }
    @Composable private fun Content(){
        var menu by remember { mutableIntStateOf(-1) }
        val selected=remember{mutableStateListOf(0,0,0)}
        val labels=listOf(lab.getString(R.string.lab_session),lab.getString(R.string.lab_pace),lab.getString(R.string.lab_orientation))
        val choices=lab.options
        Column(Modifier.fillMaxSize().safeDrawingPadding(),horizontalAlignment=Alignment.CenterHorizontally){Column(Modifier.widthIn(max=520.dp).fillMaxSize().padding(horizontal=20.dp)){
            Row(Modifier.height(60.dp),verticalAlignment=Alignment.CenterVertically){IconButton({lab.finish()}){Icon(painterResource(R.drawable.sym_arrow_back),lab.getString(R.string.back))};Text(lab.getString(R.string.diagnostics),style=type.titleLarge)}
            Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)){
                Text(lab.getString(R.string.lab_acceleration),color=amber,style=type.labelLarge)
                Canvas(Modifier.fillMaxWidth().height(100.dp)){
                    frame
                    val mid=size.height/2
                    drawLine(Color.DarkGray,Offset(0f,mid),Offset(size.width,mid))
                    for(axis in 0..2)for(i in 1..99){
                        val j=(lab.cursor+i)%100
                        fun y(k:Int)=mid-lab.history[k][axis].coerceIn(-30f,30f)*mid/30
                        drawLine(colors[axis],Offset((i-1)*size.width/99,y((j+99)%100)),Offset(i*size.width/99,y(j)),2f)
                    }
                }
                Row(horizontalArrangement=Arrangement.spacedBy(14.dp)){listOf("X","Y","Z").forEachIndexed{i,s->Text(s,color=colors[i])};Text("±30 m/s²",color=palette.onSurfaceVariant)}
                labels.forEachIndexed { i,label -> Box { TextButton({menu=i},enabled=lab.out==null){Text("$label · ${choices[i][selected[i]]}")};DropdownMenu(menu==i,{menu=-1}){choices[i].forEachIndexed{j,value->DropdownMenuItem({Text(value)},onClick={selected[i]=j;lab.taskIndex=selected[0];lab.paceIndex=selected[1];lab.orientationIndex=selected[2];menu=-1})}} } }
                Controls()
                Metrics()
                Spacer(Modifier.height(16.dp))
            }
        }}
    }
    @Composable private fun Controls(){
        frame
        val recording=lab.out!=null
        val file=lab.complete.exists()&&!recording
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Button({if(recording)lab.finishRecording() else lab.begin()}){Text(if(recording)lab.getString(R.string.lab_stop) else lab.getString(R.string.lab_record))}
            TextButton({lab.begin()},enabled=file){Text(lab.getString(R.string.lab_repeat_session))}
        }
        Row {TextButton({lab.save(false)},enabled=file){Text(lab.getString(R.string.lab_export_json))};TextButton({lab.save(true)},enabled=file){Text(lab.getString(R.string.lab_share))}}
        if(lab.sessionText.isNotEmpty())Text(lab.sessionText,color=palette.onSurfaceVariant)
    }
    @Composable private fun Metrics(){
        frame
        Text(lab.getString(R.string.lab_live),color=amber,style=type.labelLarge)
        for(i in lab.selected.indices){
            val v=lab.values[i]
            Text(lab.sensorNames[i],style=type.titleMedium)
            Text(if(!lab.registered[i])lab.getString(R.string.lab_unavailable) else if(lab.last[i]==0L)lab.getString(R.string.lab_waiting) else String.format(Locale.ROOT,"%.2f   %.2f   %.2f     %.1f Hz",v[0],v[1],v[2],lab.hz[i]),color=palette.onSurfaceVariant)
        }
        Text(lab.getString(R.string.lab_recognition_label),color=amber,style=type.labelLarge)
        Text("JNI: ${lab.acks} · ${lab.reasonText(lab.reason)}\n${lab.lastDecision}\nX: ${"%.2f".format(Lab.metric(0))} m/s²\n${lab.getString(R.string.lab_strokes)}: ${lab.chops} · ${lab.getString(R.string.gestures)}: ${lab.hits}\n${lab.getString(R.string.toggle)}: ${lab.flashLabel}\n${lab.getString(R.string.lab_service)}: ${lab.getString(if(Listening.running) R.string.lab_on_state else R.string.lab_off_state)}",style=type.bodyMedium)
    }
}
