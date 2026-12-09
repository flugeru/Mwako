package com.flugel.mwako;
import android.content.Context;
import android.hardware.camera2.*;
import android.os.*;

final class Torch extends CameraManager.TorchCallback {
 final CameraManager camera; String id; Boolean on; Runnable changed;
 Torch(Context c,Runnable changed){camera=c.getSystemService(CameraManager.class);this.changed=changed;
 try {for(String key:camera.getCameraIdList()){CameraCharacteristics info=camera.getCameraCharacteristics(key);if(Boolean.TRUE.equals(info.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))){id=key;if(Integer.valueOf(1).equals(info.get(CameraCharacteristics.LENS_FACING)))break;}}camera.registerTorchCallback(this,new Handler(Looper.getMainLooper()));}catch(CameraAccessException|SecurityException ignored){id=null;}}
 public void onTorchModeChanged(String key,boolean state){if(key.equals(id)){on=state;changed.run();}}
 public void onTorchModeUnavailable(String key){if(key.equals(id)){on=null;changed.run();}}
 String error="";
 boolean toggle(){if(on==null){error="flash unavailable";return false;}try{camera.setTorchMode(id,!on);return true;}catch(CameraAccessException|IllegalArgumentException|SecurityException e){error=e.toString();on=null;changed.run();return false;}}
 void close(){camera.unregisterTorchCallback(this);}
}
