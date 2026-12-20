package com.flugel.mwako;
import android.content.Context;
import android.os.*;

// Same feedback as Motorola Moto Actions chop-chop: a single 250 ms pulse at default amplitude.
final class Haptic {
 final Vibrator vibrator;
 Haptic(Context c){
  Vibrator v=null;
  if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.S)try{VibratorManager m=c.getSystemService(VibratorManager.class);if(m!=null)v=m.getDefaultVibrator();}catch(RuntimeException ignored){}
  if(v==null)try{v=c.getSystemService(Vibrator.class);}catch(RuntimeException ignored){}
  vibrator=v;
 }
 void pulse(){if(vibrator==null)return;try{vibrator.vibrate(VibrationEffect.createOneShot(250,VibrationEffect.DEFAULT_AMPLITUDE));}catch(RuntimeException ignored){}}
}
