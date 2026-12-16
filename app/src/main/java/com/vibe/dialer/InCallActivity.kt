package com.vibe.dialer.ui

import android.telecom.Call
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vibe.dialer.service.CallManager
import kotlinx.coroutines.delay

@Composable
fun ActiveCallScreen(onFinish: () -> Unit) {
    val callState by CallManager.callState.collectAsState()
    var elapsedSeconds by remember { mutableLongStateOf(0L) }

    LaunchedEffect(callState.hasActiveCall, callState.state) {
        if (!callState.hasActiveCall && callState.state == Call.STATE_DISCONNECTED) {
            delay(600)
            onFinish()
        }
    }

    LaunchedEffect(callState.state, callState.connectTimeMillis) {
        if (callState.state == Call.STATE_ACTIVE) {
            while (true) {
                val base = if (callState.connectTimeMillis > 0L) callState.connectTimeMillis else System.currentTimeMillis()
                elapsedSeconds = ((System.currentTimeMillis() - base) / 1000L).coerceAtLeast(0L)
                delay(1000L)
            }
        }
    }

    val statusText = when (callState.state) {
        Call.STATE_RINGING -> "Входящий вызов…"
        Call.STATE_DIALING, Call.STATE_CONNECTING -> "Вызов…"
        Call.STATE_HOLDING -> "На удержании"
        Call.STATE_ACTIVE -> String.format("%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60)
        Call.STATE_DISCONNECTED -> "Вызов завершён"
        else -> "Соединение…"
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 24.dp)) {
                Surface(shape = RoundedCornerShape(36.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(116.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = callState.callerName.firstOrNull()?.uppercase() ?: "?",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = callState.callerName.ifBlank { "Неизвестный номер" },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (callState.number.isNotBlank() && callState.number != callState.callerName) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = callState.number, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }
            }

            if (callState.state == Call.STATE_RINGING) {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ExpressiveRoundAction(Icons.Rounded.CallEnd, "Отклонить", MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError) { CallManager.disconnect() }
                    ExpressiveRoundAction(Icons.Rounded.Call, "Ответить", Color(0xFF1E8E3E), Color.White) { CallManager.answer() }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 24.dp)) {
                    Surface(shape = RoundedCornerShape(32.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp, horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            ExpressiveToggleChip(if (callState.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic, "Микрофон", callState.isMuted) { CallManager.toggleMute() }
                            ExpressiveToggleChip(Icons.Rounded.VolumeUp, "Динамик", callState.isSpeaker) { CallManager.toggleSpeaker() }
                            ExpressiveToggleChip(if (callState.isHolding) Icons.Rounded.PlayArrow else Icons.Rounded.Pause, if (callState.isHolding) "Вернуть" else "Пауза", callState.isHolding) { CallManager.toggleHold() }
                        }
                    }
                    Spacer(modifier = Modifier.height(28.dp))
                    ExpressiveRoundAction(Icons.Rounded.CallEnd, "Завершить", MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError) { CallManager.disconnect() }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveToggleChip(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.90f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "chip")
    val bg = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest
    val fg = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer(scaleX = scale, scaleY = scale).clip(RoundedCornerShape(24.dp)).clickable(interactionSource, null, onClick = onClick).padding(8.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp).clip(RoundedCornerShape(22.dp)).background(bg)) {
            Icon(icon, label, tint = fg, modifier = Modifier.size(28.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ExpressiveRoundAction(icon: ImageVector, label: String, containerColor: Color, contentColor: Color, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.90f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "action")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer(scaleX = scale, scaleY = scale).clickable(interactionSource, null, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(76.dp).clip(RoundedCornerShape(28.dp)).background(containerColor)) {
            Icon(icon, label, tint = contentColor, modifier = Modifier.size(34.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
    }
} 
