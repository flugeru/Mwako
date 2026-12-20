package com.flugel.mwako;
import android.app.*;
import android.os.*;
import android.content.*;

public final class Listening extends Service {
 static boolean running; Motion motion;Torch torch;Haptic haptic;
 public void onCreate(){super.onCreate();running=true;haptic=new Haptic(this);}
 public int onStartCommand(Intent i,int flags,int startId){String title=AppLanguage.wrap(this).getString(R.string.listening);
 NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("motion",title,NotificationManager.IMPORTANCE_LOW));
 startForeground(41,new Notification.Builder(this,"motion").setSmallIcon(R.drawable.flame).setContentTitle("Mwako").setContentText(title).setOngoing(true).setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,Home.class),PendingIntent.FLAG_IMMUTABLE)).build());
 if(!getSharedPreferences("settings",0).getBoolean("enabled",false)){stopSelf();return START_NOT_STICKY;}if(motion==null){torch=new Torch(this,()->{});motion=new Motion(this,()->{haptic.pulse();torch.toggle();});if(!motion.start()){getSharedPreferences("settings",0).edit().putBoolean("enabled",false).apply();stopSelf();return START_NOT_STICKY;}}return START_STICKY;}
 public IBinder onBind(Intent i){return null;} public void onDestroy(){running=false;if(motion!=null)motion.close();if(torch!=null)torch.close();super.onDestroy();}
}
