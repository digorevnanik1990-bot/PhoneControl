package app.owner.phonecontrol

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MainActivity : Activity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var status: TextView
    private lateinit var email: EditText
    private lateinit var password: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        auth = FirebaseAuth.getInstance()
        FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        buildUi()
        if (auth.currentUser != null) listenForCommands()
    }

    private fun buildUi() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            setBackgroundColor(0xFF090D18.toInt())
        }
        fun label(s: String, size: Float = 16f) = TextView(this).apply {
            text = s; textSize = size; setTextColor(0xFFEAF2FF.toInt())
            setPadding(0, 10, 0, 10)
        }
        email = EditText(this).apply { hint = "Email"; setSingleLine(); setTextColor(-1); setHintTextColor(0xFF9AA9C2.toInt()) }
        password = EditText(this).apply { hint = "Пароль"; inputType = 129; setSingleLine(); setTextColor(-1); setHintTextColor(0xFF9AA9C2.toInt()) }
        status = label("Ожидание подключения к Firebase")
        layout.addView(label("PHONE CONTROL", 26f))
        layout.addView(label("Компаньон Android"))
        layout.addView(email); layout.addView(password)
        val login = Button(this).apply { text = "Войти / создать аккаунт"; setOnClickListener { signIn() } }
        layout.addView(login)
        layout.addView(Button(this).apply {
            text = "Включить службу управления экраном"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        layout.addView(status)
        setContentView(layout)
    }

    private fun signIn() {
        val e = email.text.toString().trim()
        val p = password.text.toString()
        if (e.isBlank() || p.length < 6) { status.text = "Введите email и пароль минимум 6 символов"; return }
        auth.signInWithEmailAndPassword(e, p).addOnSuccessListener {
            status.text = "Аккаунт подключён"
            listenForCommands()
        }.addOnFailureListener {
            auth.createUserWithEmailAndPassword(e, p).addOnSuccessListener {
                status.text = "Аккаунт создан"
                listenForCommands()
            }.addOnFailureListener { err -> status.text = "Ошибка входа: ${err.localizedMessage}" }
        }
    }

    private fun listenForCommands() {
        val uid = auth.currentUser?.uid ?: return
        val ref = FirebaseDatabase.getInstance().getReference("phoneControl").child(uid).child("command")
        ref.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val command = snapshot.child("type").getValue(String::class.java) ?: return
                val id = snapshot.child("id").getValue(String::class.java) ?: ""
                if (id.isBlank()) return
                execute(command)
                ref.child("ack").setValue(mapOf("id" to id, "status" to "received"))
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                status.text = "Firebase: ${error.message}"
            }
        })
        status.text = "Слушаю команды Firebase"
    }

    private fun execute(command: String) {
        when (command) {
            "volume_up" -> volume(1)
            "volume_down" -> volume(-1)
            "lock_screen" -> PhoneAccessibilityService.instance?.performGlobalAction(
                android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN
            )
            "swipe_next" -> PhoneAccessibilityService.instance?.swipeNext()
            "power_menu" -> PhoneAccessibilityService.instance?.performGlobalAction(
                android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_POWER_DIALOG
            )
        }
    }

    private fun volume(delta: Int) {
        val audio = getSystemService(AUDIO_SERVICE) as android.media.AudioManager
        val direction = if (delta > 0) android.media.AudioManager.ADJUST_RAISE else android.media.AudioManager.ADJUST_LOWER
        audio.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC, direction, 0)
    }
}
