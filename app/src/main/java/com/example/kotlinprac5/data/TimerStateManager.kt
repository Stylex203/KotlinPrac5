package com.example.kotlinprac5.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.kotlinprac5.constants.ACTION_TICK
import com.example.kotlinprac5.constants.EXTRA_SECONDS
import com.example.kotlinprac5.constants.PERMISSION_REQUEST_CODE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow


class TimerStateManager(private val activity: ComponentActivity) {

    private val _seconds = MutableStateFlow(0)
    val seconds: StateFlow<Int> = _seconds.asStateFlow()

    private val timerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val newSeconds = intent?.getIntExtra(EXTRA_SECONDS, 0) ?: 0
            _seconds.value = newSeconds  // ✅ Обновляем StateFlow
        }
    }

    fun registerReceiver() {
        val filter = IntentFilter(ACTION_TICK)
        ContextCompat.registerReceiver(
            activity,
            timerReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        ActivityCompat.requestPermissions(
            activity,
            arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
            PERMISSION_REQUEST_CODE
        )
    }

    fun unregisterReceiver() {
        activity.unregisterReceiver(timerReceiver)
    }
}