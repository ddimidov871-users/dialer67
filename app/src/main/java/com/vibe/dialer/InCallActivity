package com.vibe.dialer

import android.os.Bundle
import android.telecom.Call
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibe.dialer.telecom.ExpressiveInCallService
import kotlinx.coroutines.flow.collectLatest

class InCallActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        setContent { AppTheme { InCallScreen() } }
    }
}

@Composable
private fun InCallScreen() {
    val state by ExpressiveInCallService.call.collectAsState()
    val transition = rememberInfiniteTransition(label = "callCookie")
    val rotation by transition.animateFloat(0f, 360f, infiniteRepeatable(tween(11000), RepeatMode.Restart), label = "rotate")
    val pulse by transition.animateFloat(.96f, 1.04f, infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "pulse")
    val incoming = state.incoming
    val bg = Color(0xFF211923)
    Column(
        Modifier.fillMaxSize().background(bg).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(36.dp))
            Text(if (incoming) "ВХОДЯЩИЙ ЗВОНОК" else "ЗВОНОК", color = Color(0xFFD8B6E8), letterSpacing = 2.sp, fontSize = 12.sp)
            Spacer(Modifier.height(34.dp))
            Box(
                Modifier.size(164.dp).scale(pulse).rotate(rotation)
                    .background(Color(0xFF9B6AB0), CookieAvatarShape),
                contentAlignment = Alignment.Center
            ) { Text("✿", fontSize = 66.sp, color = Color.White) }
            Spacer(Modifier.height(28.dp))
            Text(state.number.ifBlank { "Неизвестный номер" }, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(
                when (state.state) {
                    Call.STATE_RINGING -> "Звонит…"
                    Call.STATE_ACTIVE -> "Разговор"
                    Call.STATE_HOLDING -> "На удержании"
                    Call.STATE_DIALING -> "Вызов…"
                    Call.STATE_CONNECTING -> "Соединение…"
                    else -> "Ожидание звонка"
                },
                color = Color(0xFFC9B7D0), fontSize = 15.sp
            )
        }
        if (incoming) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                RoundCallButton(Color(0xFFB94D62), "Отклонить", Icons.Default.CallEnd) { ExpressiveInCallService.reject() }
                RoundCallButton(Color(0xFF54A879), "Ответить", Icons.Default.Call) { ExpressiveInCallService.answer() }
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    RoundCallButton(if (state.muted) Color(0xFFB99BC9) else Color(0xFF55435F), if (state.muted) "Микрофон вкл." else "Микрофон", if (state.muted) Icons.Default.MicOff else Icons.Default.Mic) { ExpressiveInCallService.setMuted(!state.muted) }
                    RoundCallButton(if (state.speaker) Color(0xFFB99BC9) else Color(0xFF55435F), "Динамик", Icons.Default.VolumeUp) { ExpressiveInCallService.setSpeaker(!state.speaker) }
                    RoundCallButton(Color(0xFF55435F), if (state.held) "Продолжить" else "Удержать", if (state.held) Icons.Default.PlayArrow else Icons.Default.Pause) { ExpressiveInCallService.hold() }
                }
                Spacer(Modifier.height(38.dp))
                RoundCallButton(Color(0xFFB94D62), "Завершить", Icons.Default.CallEnd) { ExpressiveInCallService.disconnect() }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun RoundCallButton(color: Color, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier.size(66.dp),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = color, contentColor = Color.White)
        ) { Icon(icon, contentDescription = label, modifier = Modifier.size(27.dp)) }
        Spacer(Modifier.height(8.dp))
        Text(label, color = Color.White, fontSize = 11.sp)
    }
}

private val CookieAvatarShape = androidx.compose.ui.graphics.GenericShape { size, _ ->
    val w = size.width; val h = size.height
    moveTo(w*.5f,h*.03f)
    cubicTo(w*.68f,h*.01f,w*.76f,h*.12f,w*.88f,h*.10f)
    cubicTo(w*1.02f,h*.22f,w*.91f,h*.37f,w*.96f,h*.50f)
    cubicTo(w*.91f,h*.64f,w*1.02f,h*.78f,w*.88f,h*.90f)
    cubicTo(w*.75f,h*.88f,w*.67f,h*.98f,w*.5f,h*.96f)
    cubicTo(w*.33f,h*.98f,w*.25f,h*.88f,w*.12f,h*.90f)
    cubicTo(w*-.02f,h*.78f,w*.09f,h*.64f,w*.04f,h*.50f)
    cubicTo(w*.09f,h*.36f,w*-.02f,h*.22f,w*.12f,h*.10f)
    cubicTo(w*.25f,h*.12f,w*.32f,h*.02f,w*.5f,h*.03f)
    close()
} 
