package com.leya.app
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.util.Locale

val Night = Color(0xFF0A1320); val Mint = Color(0xFF5ED6C0); val Pearl = Color(0xFFEAF0F3); val Deep = Color(0xFF16384A)

class MainActivity : FragmentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE) // يمنع لقطات الشاشة
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(colorScheme = darkColorScheme(primary = Mint, background = Night, surface = Deep, onBackground = Pearl, onSurface = Pearl)) {
                    var ok by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) { unlock { ok = true } }
                    Box(Modifier.fillMaxSize().background(Night).systemBarsPadding().padding(16.dp)) {
                        if (ok) Home() else Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ليا", fontSize = 56.sp, color = Pearl)
                            Button(onClick = { unlock { ok = true } }) { Text("افتح بالبصمة") }
                        }
                    }
                }
            }
        }
    }
    private fun unlock(done: () -> Unit) {
        val p = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(r: BiometricPrompt.AuthenticationResult) = done()
        })
        p.authenticate(BiometricPrompt.PromptInfo.Builder().setTitle("ليا").setAllowedAuthenticators(BIOMETRIC_STRONG or DEVICE_CREDENTIAL).build())
    }
}

@Composable fun Home() {
    val c = LocalContext.current; val store = remember { Store(c) }
    var reply by remember { mutableStateOf("اضغط الزر وقل: ليا ...") }
    var tick by remember { mutableIntStateOf(0) }
    val tts = remember { TextToSpeech(c) { }.also { it.language = Locale("ar") } }
    val mic = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        if (r.resultCode == Activity.RESULT_OK) {
            val said = r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: return@rememberLauncherForActivityResult
            reply = Commands.run(c, store, said); tick++
            tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "r")
        }
    }
    val apps = listOf("واتساب" to "com.whatsapp", "الرسائل" to "com.google.android.apps.messaging", "تيليجرام" to "org.telegram.messenger")
    val allowed = remember { mutableStateMapOf<String, Boolean>().apply { apps.forEach { put(it.second, it.second in store.allowed()) } } }
    key(tick) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text("ليا", fontSize = 40.sp, color = Pearl); Text(reply, color = Mint) }
            item {
                Button(onClick = {
                    mic.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA"))
                }, Modifier.fillMaxWidth()) { Text("تحدث إلى ليا") }
            }
            item { Text("صلاحيات التطبيقات", color = Pearl, fontSize = 18.sp) }
            items(apps) { (name, pkg) ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(name, color = Pearl, modifier = Modifier.weight(1f))
                    Switch(checked = allowed[pkg] == true, onCheckedChange = { allowed[pkg] = it; store.setAllowed(pkg, it) })
                }
            }
            item { OutlinedButton(onClick = { c.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }) { Text("منح ليا الوصول للإشعارات") } }
            item { Text("المهام والملاحظات", color = Pearl, fontSize = 18.sp) }
            items(store.items()) { (t, x) -> Text("• [$t] $x", color = Pearl) }
            item { Text("الرسائل الواردة", color = Pearl, fontSize = 18.sp) }
            items(store.inbox()) { m -> Text((if (m.getBoolean("imp")) "⭐ " else "") + m.getString("from") + ": " + m.getString("text"), color = Pearl) }
        }
    }
}
