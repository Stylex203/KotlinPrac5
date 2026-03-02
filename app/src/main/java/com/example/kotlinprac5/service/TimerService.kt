package com.example.kotlinprac5.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.kotlinprac5.constants.*
import kotlinx.coroutines.*

class TimerService : Service() {
    private var seconds = 0
    private var job: Job? = null

    override fun onCreate() {
        super.onCreate()
        Log.d("TimerService", "onCreate called")
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("TimerService", "onStartCommand called, seconds: $seconds")

        val notification = createNotification(0).build()
        startForeground(NOTIFICATION_ID, notification)
        Log.d("TimerService", "startForeground called")

        job?.cancel()
        job = CoroutineScope(Dispatchers.Main).launch {
            while (isActive) {
                delay(1000)
                seconds++
                Log.d("TimerService", "Tick: $seconds")
                updateNotification(seconds)
                broadcastUpdate(seconds)
            }
        }
        Log.d("TimerService", "Timer coroutine started")
        return START_STICKY
    }

    private fun broadcastUpdate(value: Int) {
        Log.d("TimerDebug", "Sending broadcast: $value")
        val intent = Intent(ACTION_TICK).apply {
            setPackage(packageName)  // ✅ ИСПРАВЛЕНИЕ Lint ошибки
        }
        intent.putExtra(EXTRA_SECONDS, value)
        sendBroadcast(intent)
    }

    private fun updateNotification(currentSeconds: Int) {
        val notification = createNotification(currentSeconds).build()
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotification(value: Int): NotificationCompat.Builder {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Таймер запущен")
            .setContentText("Прошло $value секунд")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Timer Service Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        Log.d("TimerService", "onDestroy called")
        job?.cancel()
        super.onDestroy()
    }
}