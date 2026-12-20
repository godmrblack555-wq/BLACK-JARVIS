package com.black.blackjarvis

import ai.picovoice.porcupine.Porcupine
import ai.picovoice.porcupine.PorcupineException
import ai.picovoice.porcupine.PorcupineManager
import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log

class WakeWordService : Service() {
    private var manager: PorcupineManager? = null
    private val channelId = "black_jarvis_wake"

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val notification = Notification.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("BLACK JARVIS is listening")
            .setContentText("Wake word: JARVIS • Tap to open assistant")
            .setContentIntent(
                PendingIntent.getActivity(
                    this, 1, Intent(this, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .setOngoing(true)
            .build()
        startForeground(41, notification)

        val key = getSharedPreferences("black_jarvis", Context.MODE_PRIVATE)
            .getString("picovoice_key", BuildConfig.PICOVOICE_ACCESS_KEY).orEmpty()

        if (key.isBlank()) {
            Log.e("BLACK_JARVIS", "Picovoice AccessKey missing")
            stopSelf()
            return
        }

        try {
            manager = PorcupineManager.Builder()
                .setAccessKey(key)
                .setKeyword(Porcupine.BuiltInKeyword.JARVIS)
                .build(this) {
                    showWakeNotification()
                }
            manager?.start()
        } catch (e: PorcupineException) {
            Log.e("BLACK_JARVIS", "Wake engine failed", e)
            stopSelf()
        } catch (e: Exception) {
            Log.e("BLACK_JARVIS", "Service failed", e)
            stopSelf()
        }
    }

    private fun showWakeNotification() {
        val open = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val pi = PendingIntent.getActivity(
            this, 2, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("BLACK JARVIS heard you")
            .setContentText("Tap to open and speak your command.")
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(42, notification)
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(channelId, "BLACK JARVIS microphone", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    override fun onDestroy() {
        WakeState.running = false
        try { manager?.stop() } catch (_: Exception) {}
        try { manager?.delete() } catch (_: Exception) {}
        manager = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
