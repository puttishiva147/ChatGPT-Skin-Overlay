package com.chatgpt.overlay

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val Bg = Color(0xFF212121)
private val Panel = Color(0xFF2F2F2F)
private val MainText = Color(0xFFECECEC)
private val Muted = Color(0xFF9B9B9B)
private data class ChatMessage(val text: String, val fromUser: Boolean, val sender: String = "", val source: String = "")

class MainActivity : ComponentActivity() {
    private var refreshMessages: (() -> Unit)? = null
    private val updateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) { refreshMessages?.invoke() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { registerReceiver(updateReceiver, IntentFilter(WhatsAppNotificationListener.ACTION_MESSAGES_UPDATED), RECEIVER_NOT_EXPORTED) }
        val prefs = getSharedPreferences("local_demo", MODE_PRIVATE)
        setContent {
            var messages by remember { mutableStateOf(loadMessages(prefs.getString("messages", null))) }
            var draft by remember { mutableStateOf("") }
            var notificationAccess by remember { mutableStateOf(hasNotificationAccess()) }
            var senderFilter by remember { mutableStateOf(prefs.getString("sender_filter", "").orEmpty()) }
            refreshMessages = {
                messages = loadMessages(prefs.getString("messages", null))
                notificationAccess = hasNotificationAccess()
            }
            fun save(items: List<ChatMessage>) {
                val array = JSONArray()
                items.forEach { array.put(JSONObject().put("text", it.text).put("user", it.fromUser).put("sender", it.sender).put("source", it.source)) }
                prefs.edit().putString("messages", array.toString()).apply()
            }
            MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Bg, onSurface = MainText, primary = Color.White)) {
                Column(Modifier.fillMaxSize().background(Bg)) {
                    Row(Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("☰", color = MainText, fontSize = 22.sp, modifier = Modifier.clickable { messages = emptyList(); save(messages) })
                            Spacer(Modifier.width(18.dp))
                            Text("ChatGPT", color = MainText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Text("  ⌄", color = Muted, fontSize = 18.sp)
                        }
                        Text("＋", color = MainText, fontSize = 25.sp, modifier = Modifier.clickable { messages = emptyList(); save(messages) })
                    }
                    HorizontalDivider(color = Color(0xFF343434), thickness = 0.5.dp)
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (notificationAccess) "WhatsApp sync: enabled" else "Connect WhatsApp message previews", color = Muted, fontSize = 11.sp)
                        Text(if (notificationAccess) "Settings" else "Enable", color = MainText, fontSize = 12.sp, modifier = Modifier.clickable { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) })
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Contact filter", color = Muted, fontSize = 11.sp)
                        Spacer(Modifier.width(12.dp))
                        BasicTextField(
                            value = senderFilter,
                            onValueChange = {
                                senderFilter = it
                                prefs.edit().putString("sender_filter", it).apply()
                            },
                            modifier = Modifier.weight(1f).background(Panel, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 9.dp),
                            textStyle = TextStyle(color = MainText, fontSize = 12.sp),
                            singleLine = true,
                            decorationBox = { inner -> Box {
                                if (senderFilter.isEmpty()) Text("Enter her WhatsApp display name", color = Muted, fontSize = 12.sp)
                                inner()
                            } }
                        )
                    }
                    if (messages.isEmpty()) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.size(54.dp).background(Color(0xFF303030), CircleShape), contentAlignment = Alignment.Center) { Text("✳", fontSize = 30.sp, color = MainText) }
                                Spacer(Modifier.height(18.dp))
                                Text("What’s on your mind?", fontSize = 22.sp, color = MainText, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.height(8.dp))
                                Text("Incoming WhatsApp previews will appear here", fontSize = 12.sp, color = Muted)
                            }
                        }
                    } else {
                        LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
                            items(messages) { MessageBubble(it) }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp).background(Panel, RoundedCornerShape(28.dp)).padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("＋", color = MainText, fontSize = 25.sp, modifier = Modifier.padding(end = 8.dp))
                        BasicTextField(
                            value = draft, onValueChange = { draft = it },
                            modifier = Modifier.weight(1f).heightIn(min = 28.dp, max = 110.dp),
                            textStyle = TextStyle(color = MainText, fontSize = 15.sp, lineHeight = 21.sp),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(MainText),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { draft = "" }),
                            decorationBox = { inner -> Box { if (draft.isEmpty()) Text("WhatsApp replies are sent in WhatsApp", color = Muted, fontSize = 13.sp); inner() } }
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.size(34.dp).background(Color(0xFF777777), CircleShape), contentAlignment = Alignment.Center) {
                            Text("↗", color = Color(0xFF202020), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("Unofficial companion · Incoming notification previews only", color = Muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), textAlign = TextAlign.Center)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshMessages?.invoke()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(updateReceiver) }
        refreshMessages = null
        super.onDestroy()
    }

    private fun hasNotificationAccess(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners").orEmpty()
        return enabled.contains(packageName)
    }
}

private fun loadMessages(raw: String?): List<ChatMessage> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
        val a = JSONArray(raw)
        (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            ChatMessage(o.optString("text"), o.optBoolean("user"), o.optString("sender"), o.optString("source"))
        }
    }.getOrDefault(emptyList())
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
        if (message.fromUser) {
            Box(Modifier.widthIn(max = 290.dp).background(Color(0xFF303030), RoundedCornerShape(22.dp)).padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(message.text, color = MainText, fontSize = 15.sp, lineHeight = 22.sp)
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Box(Modifier.size(28.dp).background(Color(0xFF10A37F), CircleShape), contentAlignment = Alignment.Center) { Text("✳", color = Color.White, fontSize = 17.sp) }
                Spacer(Modifier.width(12.dp))
                Column {
                    if (message.sender.isNotBlank()) Text(message.sender, color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Text(message.text, color = MainText, fontSize = 15.sp, lineHeight = 23.sp)
                }
            }
        }
    }
}