package com.vibe.dialer.telecom

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ExpressiveInCallService.ACTION_ANSWER -> ExpressiveInCallService.answer()
            ExpressiveInCallService.ACTION_REJECT -> ExpressiveInCallService.reject()
        }
    }
} 
