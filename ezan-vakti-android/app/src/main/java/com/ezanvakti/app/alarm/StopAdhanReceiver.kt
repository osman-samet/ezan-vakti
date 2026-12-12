package com.ezanvakti.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ezanvakti.app.service.AdhanPlaybackService

class StopAdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val stopIntent = Intent(context, AdhanPlaybackService::class.java).apply {
            action = AdhanPlaybackService.ACTION_STOP_ADHAN
        }
        context.startService(stopIntent)
    }
}
