package com.tecno.cpuwidget

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager

class CpuService : Service() {
    private val interval = 5000L   // milliseconds between samples
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            // skip work while the screen is off, to save battery
            if (getSystemService(PowerManager::class.java).isInteractive) {
                widgets.forEach { it.refresh(this@CpuService) }
            }
            handler.postDelayed(this, interval)
        }
    }

    override fun onCreate() {
        super.onCreate()
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel("cpu", "Dot widgets", NotificationManager.IMPORTANCE_MIN))
        startForeground(1, Notification.Builder(this, "cpu")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle("Widgets are updating")
            .build())
        handler.post(tick)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
