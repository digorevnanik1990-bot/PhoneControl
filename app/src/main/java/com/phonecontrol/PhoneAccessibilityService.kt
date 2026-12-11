package com.phonecontrol
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.media.AudioManager
import android.view.accessibility.AccessibilityEvent
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread
class PhoneAccessibilityService:AccessibilityService(){
 private val h=Handler(Looper.getMainLooper());@Volatile private var active=false
 override fun onServiceConnected(){super.onServiceConnected();active=true;poll()}
 override fun onAccessibilityEvent(e:AccessibilityEvent?){}
 override fun onInterrupt(){}
 override fun onDestroy(){active=false;super.onDestroy()}
 private fun poll(){if(!active)return
  val p=getSharedPreferences("pc",0);val base=p.getString("db",null);val token=p.getString("token",null);val uid=p.getString("uid",null)
  if(base!=null&&token!=null&&uid!=null)thread{try{
   val endpoint="$base/phoneControl/$uid/command.json?auth=$token";val c=URL(endpoint).openConnection() as HttpURLConnection
   c.connectTimeout=4000;c.readTimeout=4000;val raw=c.inputStream.bufferedReader().readText();c.disconnect()
   if(raw!="null"){run(JSONObject(raw).optString("action"));val w=URL(endpoint).openConnection() as HttpURLConnection;w.requestMethod="PUT";w.doOutput=true;w.setRequestProperty("Content-Type","application/json");w.outputStream.use{it.write("null".toByteArray())};w.inputStream.close();w.disconnect()}
  }catch(x:Exception){}}
  h.postDelayed({poll()},1800)
 }
 private fun run(a:String){h.post{when(a){
  "volume_up"->(getSystemService(AUDIO_SERVICE) as AudioManager).adjustVolume(AudioManager.ADJUST_RAISE,AudioManager.FLAG_SHOW_UI)
  "volume_down"->(getSystemService(AUDIO_SERVICE) as AudioManager).adjustVolume(AudioManager.ADJUST_LOWER,AudioManager.FLAG_SHOW_UI)
  "lock_screen"->performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
  "power_menu"->performGlobalAction(GLOBAL_ACTION_POWER_DIALOG)
  "swipe_next"->{val w=resources.displayMetrics.widthPixels.toFloat();val y=resources.displayMetrics.heightPixels*.72f;val p=Path().apply{moveTo(w*.82f,y);lineTo(w*.18f,y)};dispatchGesture(GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(p,0,280)).build(),null,null)}
 }}}
}
