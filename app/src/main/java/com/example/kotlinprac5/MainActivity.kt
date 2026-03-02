package com.example.kotlinprac5

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.kotlinprac5.data.TimerStateManager
import com.example.kotlinprac5.service.TimerService
import com.example.kotlinprac5.ui.timer.TimerScreen


class MainActivity : ComponentActivity() {

    private lateinit var timerStateManager: TimerStateManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("TimerApp", "MainActivity onCreate")

        timerStateManager = TimerStateManager(this)
        timerStateManager.registerReceiver()

        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
                    val seconds by timerStateManager.seconds.collectAsState()
                    Log.d("TimerApp", "UI seconds: $seconds")

                    TimerScreen(
                        seconds = seconds,
                        modifier = Modifier.padding(paddingValues),
                        onStart = {
                            Log.d("TimerApp", "Start button clicked")
                            startTimerService()
                        },
                        onStop = {
                            Log.d("TimerApp", "Stop button clicked")
                            stopTimerService()
                        }
                    )
                }
            }
        }
    }

    private fun startTimerService() {
        Log.d("TimerApp", "startTimerService called")
        val intent = Intent(this, TimerService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        Log.d("TimerApp", "startForegroundService sent")
    }

    private fun stopTimerService() {
        Log.d("TimerApp", "stopTimerService called")
        stopService(Intent(this, TimerService::class.java))
    }

    override fun onDestroy() {
        Log.d("TimerApp", "MainActivity onDestroy")
        timerStateManager.unregisterReceiver()
        super.onDestroy()
    }
}