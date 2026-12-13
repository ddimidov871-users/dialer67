package com.vibe.dialer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.unit.dp
import com.vibe.dialer.telecom.CallHolder
import com.vibe.dialer.ui.AppTheme

class InCallActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        setContent {
            AppTheme {
                InCallScreen(onFinish = { finish() })
            }
        }
    }
}

@Composable
fun InCallScreen(onFinish: () -> Unit) {
    val calls by CallHolder.calls.collectAsState()
    val isMuted by CallHolder.isMuted.collectAsState()
    val currentCall = calls.firstOrNull()
    var speakerOn by remember { mutableStateOf(false) }

    LaunchedEffect(calls) {
        if (calls.isEmpty()) {
            onFinish()
        }
    }

    val number = currentCall?.details?.handle?.schemeSpecificPart ?: "Unknown"

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(120.dp)) {
                        val w = size.width
                        val h = size.height
                        val path = Path().apply {
                            moveTo(w * 0.5f, 0f)
                            cubicTo(w * 0.9f, 0f, w, w * 0.1f, w, h * 0.5f)
                            cubicTo(w, h * 0.9f, w * 0.9f, h, w * 0.5f, h)
                            cubicTo(w * 0.1f, h, 0f, h * 0.9f, 0f, h * 0.5f)
                            cubicTo(0f, w * 0.1f, w * 0.1f, 0f, w * 0.5f, 0f)
                            close()
                        }
                        drawPath(path = path, color = androidx.compose.ui.graphics.Color(0xFF4F607E), style = Fill)
                    }
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = androidx.compose.ui.graphics.Color.White
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = number,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Active call",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 36.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = {
                        CallHolder.service?.setMuted(!isMuted)
                    },
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mute"
                    )
                }

                FilledIconButton(
                    onClick = {
                        currentCall?.disconnect()
                        onFinish()
                    },
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.CallEnd,
                        contentDescription = "End call",
                        modifier = Modifier.size(32.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = {
                        speakerOn = !speakerOn
                        val route = if (speakerOn) {
                            android.telecom.CallAudioState.ROUTE_SPEAKER
                        } else {
                            android.telecom.CallAudioState.ROUTE_EARPIECE
                        }
                        CallHolder.service?.setAudioRoute(route)
                    },
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Speaker"
                    )
                }
            }
        }
    }
} 
