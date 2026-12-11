package com.phonecontrol

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
  val prefs = getSharedPreferences("pc", 0)
  val box = LinearLayout(this).apply {
   orientation = LinearLayout.VERTICAL
   setPadding(24, 28, 24, 28)
   setBackgroundColor(Color.rgb(8, 13, 24))
  }
  fun label(value: String) = TextView(this).apply {
   text = value
   textSize = 13f
   setTextColor(Color.rgb(174, 193, 220))
   setPadding(2, 14, 2, 5)
  }
  fun input(hintText: String, saved: String = "", secret: Boolean = false) = EditText(this).apply {
   hint = hintText
   setSingleLine(true)
   textSize = 15f
   setTextColor(Color.WHITE)
   setHintTextColor(Color.rgb(145, 163, 190))
   setPadding(14, 10, 14, 10)
   background = GradientDrawable().apply {
    setColor(Color.rgb(18, 29, 48))
    cornerRadius = 14f
    setStroke(1, Color.rgb(55, 76, 106))
   }
   minHeight = (52 * resources.displayMetrics.density).toInt()
   if (secret) inputType = 129
   setText(saved)
  }
  box.addView(TextView(this).apply {
   text = "PHONE CONTROL"
   textSize = 27f
   setTextColor(Color.WHITE)
   setPadding(0, 0, 0, 8)
  })
  box.addView(TextView(this).apply {
   text = "Подключение собственного телефона"
   textSize = 14f
   setTextColor(Color.rgb(145, 163, 190))
   setPadding(0, 0, 0, 18)
  })
  box.addView(label("FIREBASE WEB API KEY"))
  val key = input("Вставь Web API Key", prefs.getString("key", "") ?: "")
  box.addView(key)
  box.addView(label("REALTIME DATABASE URL"))
  val db = input("https://…firebasedatabase.app", prefs.getString("db", "") ?: "")
  box.addView(db)
  box.addView(label("EMAIL"))
  val mail = input("Email аккаунта", prefs.getString("email", "") ?: "")
  box.addView(mail)
  box.addView(label("PASSWORD"))
  val pw = input("Пароль Firebase", "", true)
  box.addView(pw)

  val status = TextView(this).apply {
   setTextColor(Color.rgb(112, 217, 255))
   textSize = 14f
   text = "Введи настройки Firebase и данные аккаунта."
   setPadding(2, 16, 2, 12)
  }
  val connect = Button(this).apply {
   text = "ПОДКЛЮЧИТЬ FIREBASE"
   isAllCaps = false
  }
  box.addView(connect, LinearLayout.LayoutParams(-1, (56 * resources.displayMetrics.density).toInt()).apply { topMargin = (18 * resources.displayMetrics.density).toInt() })
  val accessibility = Button(this).apply {
   text = "ВКЛЮЧИТЬ ACCESSIBILITY SERVICE"
   isAllCaps = false
  }
  box.addView(accessibility, LinearLayout.LayoutParams(-1, (56 * resources.displayMetrics.density).toInt()).apply { topMargin = (10 * resources.displayMetrics.density).toInt() })
  box.addView(status)

  connect.setOnClickListener {
   if (listOf(key, db, mail, pw).any { it.text.isBlank() }) {
    status.text = "Заполни все четыре поля."
    return@setOnClickListener
   }
   val apiKey = key.text.toString().trim()
   val databaseUrl = db.text.toString().trim().trimEnd('/')
   val email = mail.text.toString().trim()
   val password = pw.text.toString()
   (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
    .hideSoftInputFromWindow(pw.windowToken, 0)
   connect.isEnabled = false
   status.text = "Подключение…"
   thread {
    try {
     val c = URL("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=$apiKey").openConnection() as HttpURLConnection
     c.requestMethod = "POST"
     c.connectTimeout = 12000
     c.readTimeout = 12000
     c.doOutput = true
     c.setRequestProperty("Content-Type", "application/json")
     c.outputStream.use {
      it.write(JSONObject().put("email", email).put("password", password).put("returnSecureToken", true).toString().toByteArray())
     }
     val code = c.responseCode
     val raw = (if (code in 200..299) c.inputStream else c.errorStream).bufferedReader().use { it.readText() }
     c.disconnect()
     if (code !in 200..299) {
      val message = try { JSONObject(raw).getJSONObject("error").optString("message", "Firebase sign-in failed") } catch (_: Exception) { "Firebase sign-in failed" }
      throw Exception(message)
     }
     val result = JSONObject(raw)
     prefs.edit()
      .putString("key", apiKey)
      .putString("db", databaseUrl)
      .putString("email", email)
      .putString("token", result.getString("idToken"))
      .putString("uid", result.getString("localId"))
      .apply()
     runOnUiThread { status.text = "Firebase подключён. Теперь включи службу доступности."; connect.isEnabled = true }
    } catch (e: Exception) {
     runOnUiThread {
      status.text = "Ошибка подключения: проверь API Key, URL, Email/пароль и Firebase Auth."
      connect.isEnabled = true
     }
    }
   }
  }
  accessibility.setOnClickListener {
   startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
  }
  val scroll = ScrollView(this).apply {
   isFillViewport = true
   setBackgroundColor(Color.rgb(8, 13, 24))
   addView(box)
  }
  setContentView(scroll)
 }
}
