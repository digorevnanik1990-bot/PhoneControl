package com.phonecontrol
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread
class MainActivity:Activity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  val box=LinearLayout(this).apply{orientation=1;setPadding(28,36,28,24);setBackgroundColor(0xFF080D18.toInt())}
  fun input(h:String,secret:Boolean=false)=EditText(this).apply{hint=h;setSingleLine();setTextColor(-1);setHintTextColor(0xFF9EADC4.toInt());if(secret)inputType=129}
  val key=input("Firebase Web API Key");val db=input("Realtime Database URL");val mail=input("Email");val pw=input("Password",true)
  box.addView(TextView(this).apply{text="PHONE CONTROL";textSize=26f;setTextColor(-1)})
  listOf(key,db,mail,pw).forEach{box.addView(it,LinearLayout.LayoutParams(-1,58))}
  val status=TextView(this).apply{setTextColor(-1);text="Enter Firebase settings and account."}
  box.addView(Button(this).apply{text="Connect Firebase";setOnClickListener{
   if(listOf(key,db,mail,pw).any{it.text.isBlank()}){status.text="Fill all fields";return@setOnClickListener}
   status.text="Connecting…"
   thread{try{
    val c=URL("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key="+key.text).openConnection() as HttpURLConnection
    c.requestMethod="POST";c.doOutput=true;c.setRequestProperty("Content-Type","application/json")
    c.outputStream.use{it.write(JSONObject().put("email",mail.text.toString()).put("password",pw.text.toString()).put("returnSecureToken",true).toString().toByteArray())}
    val raw=(if(c.responseCode in 200..299)c.inputStream else c.errorStream).bufferedReader().readText()
    if(c.responseCode !in 200..299)throw Exception("Firebase sign-in failed")
    val o=JSONObject(raw);getSharedPreferences("pc",0).edit().putString("db",db.text.toString().trimEnd('/')).putString("token",o.getString("idToken")).putString("uid",o.getString("localId")).apply()
    runOnUiThread{status.text="Firebase connected. Enable Accessibility below."}
   }catch(x:Exception){runOnUiThread{status.text="Connection failed. Check Firebase settings and login."}}}
  }})
  box.addView(Button(this).apply{text="Enable Accessibility service";setOnClickListener{startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}})
  box.addView(status);setContentView(ScrollView(this).apply{addView(box)})
 }
}
