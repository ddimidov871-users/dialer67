package com.vibe.dialer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.vibe.dialer.service.CallManager
import com.vibe.dialer.ui.ActiveCallScreen
import com.vibe.dialer.ui.ExpressiveDialerTheme

class InCallActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpressiveDialerTheme {
                val callState by CallManager.callState.collectAsState()
                ActiveCallScreen(
                    state = callState,
                    onAnswer = { CallManager.answer() },
                    onDisconnect = {
                        CallManager.disconnect()
                        finish()
                    },
                    onToggleMute = { CallManager.toggleMute() },
                    onToggleSpeaker = { CallManager.toggleSpeaker() },
                    onToggleHold = { CallManager.toggleHold() },
                    onPlayDtmf = { digit -> CallManager.playDtmf(digit) }
                )
            }
        }
    }
}
