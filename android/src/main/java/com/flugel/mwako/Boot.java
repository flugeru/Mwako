package com.flugel.mwako;
import android.content.*;

// Restores gesture listening after a reboot or an app update, only when the user left it enabled.
public final class Boot extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
  String action=i==null?null:i.getAction();
  if(!Intent.ACTION_BOOT_COMPLETED.equals(action)&&!Intent.ACTION_MY_PACKAGE_REPLACED.equals(action))return;
  SharedPreferences p=c.getSharedPreferences("settings",0);
  if(!p.getBoolean("enabled",false)||!p.getBoolean("background",true))return;
  try{c.startForegroundService(new Intent(c,Listening.class));}catch(RuntimeException ignored){}
 }
}
