package com.example.todoapp.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.todoapp.MainActivity
import com.example.todoapp.R
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class PomodoroService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var timerJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    companion object {
        private val _remainingTimeMs = MutableStateFlow(0L)
        val remainingTimeMs = _remainingTimeMs.asStateFlow()

        private val _isRunning = MutableStateFlow(false)
        val isRunning = _isRunning.asStateFlow()

        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "pomodoro_timer"
    }

    override fun onCreate() {
        super.onCreate()
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "PomodoroApp:TimerWakeLock")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        when (action) {
            "START" -> {
                val duration = intent.getLongExtra("DURATION_MS", 0L)
                startTimer(duration)
            }
            "STOP" -> stopTimer()
        }

        return START_STICKY
    }

    private fun startTimer(duration: Long) {
        timerJob?.cancel()
        _remainingTimeMs.value = duration
        _isRunning.value = true

        // Acquire WakeLock to keep CPU running when screen is off
        wakeLock?.acquire(duration + 10000) // Buffer of 10 seconds

        startForeground(NOTIFICATION_ID, createNotification(duration))

        timerJob = serviceScope.launch {
            while (_remainingTimeMs.value > 0) {
                delay(1000)
                _remainingTimeMs.value = (_remainingTimeMs.value - 1000).coerceAtLeast(0)
                updateNotification(_remainingTimeMs.value)
            }
            _isRunning.value = false
            // Optional: Broadcast completion or update state to trigger next phase
            stopTimer()
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        _isRunning.value = false
        if (wakeLock?.isHeld == true) wakeLock?.release()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotification(timeMs: Long): Notification {
        val minutes = (timeMs / 1000) / 60
        val seconds = (timeMs / 1000) % 60
        val timeStr = "%02d:%02d".format(minutes, seconds)

        val pendingIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(CHANNEL_ID, "Pomodoro Timer", NotificationManager.IMPORTANCE_LOW)
            notificationManager.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Pomodoro Active ($timeStr)")
            .setContentText("Focus session in progress")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun updateNotification(timeMs: Long) {
        val notification = createNotification(timeMs)
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        if (wakeLock?.isHeld == true) wakeLock?.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
