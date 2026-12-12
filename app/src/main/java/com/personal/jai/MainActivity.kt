package com.personal.jai

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.SpeechRecognizer
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Midnight = Color(0xFF07111D)
private val Panel = Color(0xFF101F2E)
private val Cyan = Color(0xFF44E5E5)

data class ChatMessage(val text: String, val fromJai: Boolean)

class MainActivity : ComponentActivity() {
    private var speechEngine: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speechEngine = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                speechEngine?.language = Locale.getDefault()
            }
        }
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Cyan,
                onPrimary = Midnight,
                background = Midnight,
                surface = Panel,
                onSurface = Color(0xFFEAF4FF)
            )) {
                JaiHome(
                    onSpeak = { text -> speechEngine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jai-reply") }
                )
            }
        }
    }

    override fun onDestroy() {
        speechEngine?.stop()
        speechEngine?.shutdown()
        speechEngine = null
        super.onDestroy()
    }
}

@Composable
private fun JaiHome(onSpeak: (String) -> Unit) {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("jai_chat", 0) }
    val messages = remember {
        mutableStateListOf<ChatMessage>().apply {
            val saved = preferences.getString("messages", null)
            if (saved.isNullOrBlank()) {
                add(ChatMessage("Hi! I'm JAI. I can help with simple offline questions in this starter version.", true))
            } else {
                saved.split("\n").forEach { line ->
                    val divider = line.indexOf('|')
                    if (divider >= 0) add(ChatMessage(line.substring(divider + 1), line.substring(0, divider) == "J"))
                }
            }
        }
    }
    var draft by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }
    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                draft = spoken
                notice = null
            }
        }
    }

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val answer = offlineReply(trimmed)
        messages.add(ChatMessage(trimmed, false))
        messages.add(ChatMessage(answer, true))
        preferences.edit().putString(
            "messages",
            messages.joinToString("\n") { "${if (it.fromJai) "J" else "U"}|${it.text.replace("\n", " ")}" }
        ).apply()
        draft = ""
        onSpeak(answer)
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Midnight).padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            JaiAvatar()
            Column {
                Text("JAI", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("PERSONAL ASSISTANT  ·  OFFLINE", color = Cyan, fontSize = 10.sp, letterSpacing = 1.2.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("YOUR ASSISTANT", color = Cyan, fontSize = 11.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(5.dp))
                Text("Ready when you are.", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text("This starter uses on-device replies and Android voice services. No online AI is connected.", color = Color(0xFF9FB2C4), fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("CHAT", color = Color(0xFF9FB2C4), fontSize = 11.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            reverseLayout = false
        ) {
            items(messages) { message ->
                ChatBubble(message)
            }
        }
        if (notice != null) {
            Text(notice.orEmpty(), color = Color(0xFFFFC56B), fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Message JAI...", color = Color(0xFF8293A3)) },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send(draft) })
            )
            Button(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to JAI")
                    }
                    if (SpeechRecognizer.isRecognitionAvailable(context)) {
                        speechLauncher.launch(intent)
                        notice = null
                    } else {
                        notice = "No speech-recognition service is available. You can still type your message."
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Panel),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Text("MIC", color = Cyan, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { send(draft) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Cyan)
        ) {
            Text("SEND", color = Midnight, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun JaiAvatar() {
    val transition = rememberInfiniteTransition(label = "jai-pulse")
    val scale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "avatar-scale"
    )
    Box(
        modifier = Modifier.size(56.dp).scale(scale).background(Cyan.copy(alpha = 0.12f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(38.dp).background(Cyan.copy(alpha = 0.2f), CircleShape), contentAlignment = Alignment.Center) {
            Text("J", color = Cyan, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromJai) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            color = if (message.fromJai) Panel else Color(0xFF153A4A),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(if (message.fromJai) "JAI" else "YOU", color = if (message.fromJai) Cyan else Color(0xFF9DD2E2), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(message.text, color = Color(0xFFEAF4FF), fontSize = 14.sp)
            }
        }
    }
}

private fun offlineReply(input: String): String {
    val message = input.lowercase(Locale.ROOT)
    return when {
        listOf("hello", "hi", "hey", "namaste", "नमस्ते", "hola", "bonjour")
            .any { message == it || message.startsWith("$it ") } ->
            "Hello! I'm here and ready to help. This basic version works offline."
        listOf("time", "samay", "समय").any(message::contains) ->
            "It's ${SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())} on this device."
        listOf("date", "today", "tarikh", "तारीख", "आज").any(message::contains) ->
            "Today is ${SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())}."
        listOf("your name", "who are you", "tum kaun", "तुम कौन").any(message::contains) ->
            "I'm JAI, your personal assistant starter app."
        else ->
            "I received your message, but advanced AI answers need an online AI service that is not connected yet. I won't pretend this starter has that capability."
    }
}
