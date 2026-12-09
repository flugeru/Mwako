package com.flugel.mwako;
import android.content.*;
import android.hardware.*;

final class Motion implements SensorEventListener {
 static {System.loadLibrary("mwako");}
 static native void reset(); static native boolean feed(long t,float x,float y,float z,float gyro,float threshold,int count);
 final SensorManager sensors; final SharedPreferences prefs; final Runnable hit; float spin; boolean pocket;
 Motion(Context c,Runnable hit){sensors=c.getSystemService(SensorManager.class);prefs=c.getSharedPreferences("settings",0);this.hit=hit;}
 boolean start(){reset();Sensor a=sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER,true);if(a==null)a=sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);if(a==null||!sensors.registerListener(this,a,20000))return false;
 for(int type:new int[]{Sensor.TYPE_GYROSCOPE,Sensor.TYPE_PROXIMITY}){Sensor s=sensors.getDefaultSensor(type);if(s!=null)sensors.registerListener(this,s,type==Sensor.TYPE_PROXIMITY?SensorManager.SENSOR_DELAY_NORMAL:40000);}return true;}
 public void onSensorChanged(SensorEvent e){float[] v=e.values;switch(e.sensor.getType()){case Sensor.TYPE_PROXIMITY:pocket=v[0]<Math.min(5,e.sensor.getMaximumRange());if(pocket)reset();break;
 case Sensor.TYPE_GYROSCOPE:spin=(float)Math.sqrt(v[0]*v[0]+v[1]*v[1]+v[2]*v[2]);break;
 default:if(!pocket&&feed(e.timestamp/1000000,v[0],v[1],v[2],spin,14-prefs.getInt("sensitivity",6),prefs.getInt("count",2)))hit.run();}}
 public void onAccuracyChanged(Sensor s,int a){} void close(){sensors.unregisterListener(this);reset();}
}
