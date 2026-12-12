package com.vibe.dialer.telecom

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_ANSWER -> ExpressiveInCallService.answer()
            ACTION_REJECT -> ExpressiveInCallService.reject()
        }
    }

    companion object {
        const val ACTION_ANSWER = "com.vibe.dialer.ACTION_ANSWER"
        const val ACTION_REJECT = "com.vibe.dialer.ACTION_REJECT"
    }
} 
