package com.chatgpt.overlay

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.content.Intent
import org.json.JSONArray
import org.json.JSONObject

class WhatsAppNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName
        if (pkg != "com.whatsapp" && pkg != "com.whatsapp.w4b") return
        if (sbn.isGroup) return

        val extras = sbn.notification.extras ?: return
        val sender = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim().orEmpty()
        if (sender.isBlank() || text.isBlank() || text == "‎You have a new message") return
        val filter = getSharedPreferences("local_demo", MODE_PRIVATE).getString("sender_filter", "").orEmpty().trim()
        if (filter.isNotEmpty() && !sender.contains(filter, ignoreCase = true)) return

        val prefs = getSharedPreferences("local_demo", MODE_PRIVATE)
        val old = runCatching { JSONArray(prefs.getString("messages", "[]")) }.getOrDefault(JSONArray())
        val signature = "$sender|$text"
        if (old.length() > 0 && old.optJSONObject(old.length() - 1)?.optString("signature") == signature) return
        val next = JSONArray()
        val start = (old.length() - 79).coerceAtLeast(0)
        for (i in start until old.length()) next.put(old.getJSONObject(i))
        next.put(JSONObject()
            .put("text", text)
            .put("user", false)
            .put("sender", sender)
            .put("signature", signature)
            .put("source", "whatsapp"))
        prefs.edit().putString("messages", next.toString()).apply()
        sendBroadcast(Intent(ACTION_MESSAGES_UPDATED).setPackage(packageName))
    }

    companion object {
        const val ACTION_MESSAGES_UPDATED = "com.chatgpt.overlay.MESSAGES_UPDATED"
    }
}