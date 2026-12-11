package com.flugel.mwako;

import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.hardware.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.*;

public final class Lab extends androidx.activity.ComponentActivity implements SensorEventListener {
    static {System.loadLibrary("mwako");}
    static native void reset();
    static native int step(long ms,float x,float y,float z,float spin,float threshold,int goal);
    static native float metric(int index);
    static final int[] TYPES={1,4,10,9,8};
    static final String[] NAMES={"Aceleração · m/s²","Giro · rad/s","Linear · m/s²","Gravidade · m/s²","Proximidade · cm"};
    static final String[] REASONS={"Aguardando","Inicialização","Intervalo inválido / reinício","Abaixo do limiar","Giro excessivo","Movimento vertical","Bloqueio temporário","Sequência expirada","Aguardando frenagem","Corte aceito","Gesto completo","Frenagem insuficiente no prazo","Início do corte","Intervalo curto","Mudança de direção","Proximidade bloqueada"};
    final Sensor[] selected=new Sensor[5]; final boolean[] registered=new boolean[5];
    final long[] last=new long[5]; final float[][] values=new float[5][3]; final double[] hz=new double[5];
    final float[][] history=new float[100][3]; int cursor,reason,hits,chops,goal,acks;
    long lastPaint; float threshold,spin; boolean near; String lastDecision="—",flash="—";
    SensorManager manager; Torch torch; BufferedWriter out; File draft,complete; boolean first; Uri exported;
    int taskIndex, paceIndex, orientationIndex;
    String sessionText="";
    String[][] options;
    String[] sensorNames;
    String flashLabel="—";
    protected void attachBaseContext(Context base){super.attachBaseContext(AppLanguage.wrap(base));}
    String[] labels(int... ids){String[] labels=new String[ids.length];for(int i=0;i<ids.length;i++)labels[i]=getString(ids[i]);return labels;}
    String reasonText(int code){int id;switch(code){case 1:id=R.string.lab_init;break;case 2:id=R.string.lab_gap;break;case 3:id=R.string.lab_below;break;case 6:id=R.string.lab_cooldown;break;case 8:id=R.string.lab_reversal;break;case 9:id=R.string.lab_accepted;break;case 10:id=R.string.lab_complete;break;case 12:id=R.string.lab_started;break;case 15:id=R.string.lab_blocked;break;default:id=R.string.lab_waiting;}return getString(id);}
    final LabUi ui=new LabUi(this);
    public void onCreate(Bundle state){super.onCreate(state);manager=getSystemService(SensorManager.class);draft=new File(getFilesDir(),"diagnostic.part");complete=new File(getFilesDir(),"diagnostic.json");options=new String[][]{labels(R.string.lab_two,R.string.lab_three,R.string.lab_walk,R.string.lab_everyday,R.string.lab_stationary),labels(R.string.lab_normal,R.string.lab_slow,R.string.lab_fast),labels(R.string.lab_portrait,R.string.lab_landscape,R.string.lab_face_up,R.string.lab_other)};sensorNames=labels(R.string.lab_acceleration,R.string.lab_rotation,R.string.lab_linear,R.string.lab_gravity,R.string.lab_proximity);String[] units={"m/s²","rad/s","m/s²","m/s²","cm"};for(int i=0;i<units.length;i++)sensorNames[i]+=" · "+units[i];ui.install();}
    void controls(){ui.update();}
    void restartEngine(){reset();spin=0;near=false;acks=hits=chops=reason=0;lastDecision="—";Arrays.fill(last,0);Arrays.fill(hz,0);threshold=14-getSharedPreferences("settings",0).getInt("sensitivity",6);goal=taskIndex==1?3:taskIndex==0?2:getSharedPreferences("settings",0).getInt("count",2);}
    protected void onStart(){super.onStart();stopService(new Intent(this,Listening.class));restartEngine();torch=new Torch(this,()->{if(torch!=null)flashEvent("callback: "+torch.on);});for(int i=0;i<5;i++){Sensor s=i==0?manager.getDefaultSensor(1,true):null;if(s==null)s=manager.getDefaultSensor(TYPES[i]);selected[i]=s;registered[i]=s!=null&&manager.registerListener(this,s,i==1?40000:20000);}drawStatus();}
    protected void onStop(){finishRecording();manager.unregisterListener(this);torch.close();torch=null;resumeListening();super.onStop();}
    // Diagnostics suspends the production listener; bring it back when the screen is left.
    void resumeListening(){SharedPreferences p=getSharedPreferences("settings",0);if(!p.getBoolean("enabled",false)||!p.getBoolean("background",true)||isChangingConfigurations())return;try{startForegroundService(new Intent(this,Listening.class));}catch(RuntimeException ignored){}}
    JSONObject meta() throws Exception {JSONObject m=new JSONObject();m.put("schema",1).put("manufacturer",Build.MANUFACTURER).put("model",Build.MODEL).put("android",Build.VERSION.RELEASE).put("app",getPackageManager().getPackageInfo(getPackageName(),0).versionName);
        m.put("task",options[0][taskIndex]).put("pace",options[1][paceIndex]).put("orientation",options[2][orientationIndex]).put("goal",goal).put("threshold",threshold).put("configuredGoal",getSharedPreferences("settings",0).getInt("count",2)).put("serviceMode","foreground diagnostic listener; production service suspended");
        m.put("detector","lateral-x-v1").put("xLimit",Math.min(45,Math.max(15,threshold*3.75))).put("limits","Raw device X; episode >=20 ms; gap <=350 ms; sequence <=1200 ms; cooldown 750 ms; goal counts sign reversals. Legacy impulse/gravity fields unused.");
        JSONArray sensors=new JSONArray();for(Sensor s:manager.getSensorList(Sensor.TYPE_ALL)){JSONObject spec=new JSONObject();spec.put("name",s.getName()).put("type",s.getType()).put("vendor",s.getVendor()).put("version",s.getVersion()).put("resolution",s.getResolution()).put("max",s.getMaximumRange()).put("minDelayUs",s.getMinDelay()).put("maxDelayUs",s.getMaxDelay()).put("powerMa",s.getPower()).put("wakeUp",s.isWakeUpSensor());boolean used=false;for(int j=0;j<5;j++)used|=registered[j]&&s==selected[j];spec.put("registered",used);sensors.put(spec);}m.put("sensors",sensors);
        m.put("sampleColumns","type,timestampNs,deltaNs,accuracy,rawValues,reasonCode,horizontalIntensity,impulse,count,axisX,axisY,axisZ,gravityX,gravityY,gravityZ").put("units","1,9,10: m/s²; 4: rad/s; 8: cm").put("reasons",new JSONArray(Arrays.asList(REASONS)));return m;}
    void begin(){if(out!=null)return;restartEngine();exported=null;try{JSONObject m=meta();out=new BufferedWriter(new FileWriter(draft));out.write("{\"meta\":"+m+",\"events\":[\n");first=true;sessionText=getString(R.string.lab_recording)+" · "+options[0][taskIndex];flashEvent("initial: "+torch.on);}catch(Exception e){failed(e);}controls();}
    void failed(Exception e){if(out!=null)try{out.close();}catch(IOException ignored){}out=null;sessionText=getString(R.string.lab_error)+": "+e.getMessage();controls();}
    void append(String s){if(out==null)return;try{if(!first)out.write(",\n");first=false;out.write(s);}catch(IOException e){failed(e);}}
    void finishRecording(){if(out==null)return;try{out.write("\n]}");out.close();out=null;java.nio.file.Files.move(draft.toPath(),complete.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);sessionText=getString(R.string.lab_saved)+" · "+complete.length()+" bytes";}catch(IOException e){failed(e);}controls();}
    void flashEvent(String event){flash=event;flashLabel=getString(event.startsWith("error")?R.string.lab_error:torch==null||torch.on==null?R.string.lab_unavailable:torch.on?R.string.lab_on_state:R.string.lab_off_state);append("{\"flash\":"+JSONObject.quote(event)+",\"timestampNs\":"+SystemClock.elapsedRealtimeNanos()+"}");}
    public void onSensorChanged(SensorEvent e){int i=0;while(i<5&&e.sensor.getType()!=TYPES[i])i++;if(i==5)return;float[] v=e.values;long dt=last[i]==0?0:e.timestamp-last[i];last[i]=e.timestamp;if(dt>0)hz[i]=1e9/dt;System.arraycopy(v,0,values[i],0,Math.min(3,v.length));
        StringBuilder sample=out==null?null:new StringBuilder().append('[').append(TYPES[i]).append(',').append(e.timestamp).append(',').append(dt).append(',').append(e.accuracy).append(',').append(Arrays.toString(v));
        if(i==4){near=v[0]<Math.min(5,e.sensor.getMaximumRange());if(near)reset();}if(i==1)spin=(float)Math.sqrt(v[0]*v[0]+v[1]*v[1]+v[2]*v[2]);
        if(i==0){System.arraycopy(v,0,history[cursor++%100],0,3);reason=near?15:step(e.timestamp/1000000,v[0],v[1],v[2],spin,threshold,goal);if(!near)acks++;if(reason==10)hits++;if(reason==9||reason==10)chops++;if(reason!=3&&reason!=6&&reason!=8)lastDecision=reasonText(reason);if(sample!=null){sample.append(',').append(reason);for(int j=0;j<9;j++)sample.append(',').append(metric(j));}}
        if(sample!=null)append(sample.append(']').toString());if(i==0&&reason==10&&out!=null){flashEvent("request: toggle");boolean ok=torch.toggle();flashEvent(ok?"accepted; awaiting callback":"error: "+torch.error);}
        if(SystemClock.uptimeMillis()-lastPaint>=150){lastPaint=SystemClock.uptimeMillis();drawStatus();}}
    public void onAccuracyChanged(Sensor s,int a){}
    void drawStatus(){ui.update();}
    void save(boolean send){if(send&&exported!=null){send();return;}Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,"Mwako-"+complete.lastModified()+".json");startActivityForResult(i,send?2:1);}
    protected void onActivityResult(int code,int result,Intent data){super.onActivityResult(code,result,data);if(result!=RESULT_OK||data==null)return;Uri uri=data.getData();if(uri==null)return;try(InputStream in=new FileInputStream(complete);OutputStream dest=getContentResolver().openOutputStream(uri,"wt")){if(dest==null)throw new IOException(getString(R.string.lab_unavailable));byte[] buf=new byte[32768];int n;while((n=in.read(buf))!=-1)dest.write(buf,0,n);}catch(Exception e){failed(e);return;}exported=uri;sessionText=getString(R.string.lab_exported);if(code==2)send();}
    void send(){Intent i=new Intent(Intent.ACTION_SEND).setType("application/json").putExtra(Intent.EXTRA_STREAM,exported).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);i.setClipData(ClipData.newRawUri("Mwako",exported));startActivity(Intent.createChooser(i,getString(R.string.lab_share)));}
}
