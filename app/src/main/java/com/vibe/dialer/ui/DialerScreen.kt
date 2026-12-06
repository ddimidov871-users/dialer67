package com.vibe.dialer.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibe.dialer.R
import com.vibe.dialer.data.PhoneRegion
import com.vibe.dialer.data.SimInfo
import com.vibe.dialer.data.flagEmoji

private val CookieShape: Shape = GenericShape { size, _ ->
    val w = size.width; val h = size.height
    moveTo(w * .50f, h * .04f)
    cubicTo(w*.68f,h*.01f,w*.76f,h*.13f,w*.88f,h*.10f)
    cubicTo(w*1.01f,h*.22f,w*.91f,h*.37f,w*.96f,h*.50f)
    cubicTo(w*.91f,h*.64f,w*1.01f,h*.78f,w*.88f,h*.90f)
    cubicTo(w*.75f,h*.87f,w*.67f,h*.99f,w*.50f,h*.96f)
    cubicTo(w*.33f,h*.99f,w*.25f,h*.87f,w*.12f,h*.90f)
    cubicTo(w*-.01f,h*.78f,w*.09f,h*.64f,w*.04f,h*.50f)
    cubicTo(w*.09f,h*.36f,w*-.01f,h*.22f,w*.12f,h*.10f)
    cubicTo(w*.25f,h*.13f,w*.32f,h*.01f,w*.50f,h*.04f)
    close()
}

@Composable
private fun CookieAvatar() {
    val transition = rememberInfiniteTransition(label = "cookieAvatar")
    val rotation by transition.animateFloat(0f, 360f, infiniteRepeatable(tween(11000), RepeatMode.Restart), label = "cookieRotation")
    val scale by transition.animateFloat(.96f, 1.04f, infiniteRepeatable(tween(950), RepeatMode.Reverse), label = "cookiePulse")
    Box(
        Modifier.size(66.dp).rotate(rotation).scale(scale).clip(CookieShape)
            .background(Brush.linearGradient(listOf(Color(0xFFB88AA8), Color(0xFF73506F), Color(0xFFD4A2B8))), CookieShape),
        contentAlignment = Alignment.Center,
    ) { Text("✦", color = Color.White, fontSize = 28.sp) }
}

private val KEYS = listOf(
    listOf("1" to "", "2" to "ABC", "3" to "DEF"),
    listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
    listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
    listOf("*" to "", "0" to "+", "#" to ""),
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DialKey(label: String, sub: String, modifier: Modifier = Modifier, onClick: () -> Unit, onLongClick: (() -> Unit)? = null) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Box(
        modifier.height(68.dp).scale(if (pressed) 0.94f else 1f).clip(CookieShape)
            .background(if (pressed) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
            .combinedClickable(interactionSource = source, indication = androidx.compose.material3.ripple(), onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.headlineMedium)
            if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialerScreen(number: String, onNumber: (String) -> Unit, sims: List<SimInfo>, home: String, onCall: (SimInfo?) -> Unit, modifier: Modifier = Modifier) {
    val regions = remember(number, home) { PhoneRegion.regionsFor(number, home) }
    val formatted = remember(number, home) { PhoneRegion.format(number, home) }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            CookieAvatar()
            Spacer(Modifier.height(10.dp))
            if (regions.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { regions.forEach { Text(flagEmoji(it), fontSize = 28.sp) } }
                Text(regions.joinToString(" · ") { PhoneRegion.countryName(it) }, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                val size = when { formatted.length > 16 -> 24.sp; formatted.length > 12 -> 30.sp; else -> 36.sp }
                Text(formatted, fontSize = size, modifier = Modifier.weight(1f).padding(horizontal = 8.dp), textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (number.isNotEmpty()) {
                    Box(Modifier.size(48.dp).clip(CookieShape).combinedClickable(onClick = { onNumber(number.dropLast(1)) }, onLongClick = { onNumber("") }), contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = stringResource(R.string.backspace))
                    }
                } else Spacer(Modifier.width(48.dp))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KEYS.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (label, sub) ->
                        DialKey(label = label, sub = sub, modifier = Modifier.weight(1f), onClick = { onNumber(number + label) }, onLongClick = if (label == "0") ({ onNumber("$number+") }) else null)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        val enabled = number.isNotBlank()
        if (sims.size >= 2) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sims.take(2).forEachIndexed { index, sim ->
                    val colors = if (index == 0) ButtonDefaults.buttonColors() else ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary, contentColor = MaterialTheme.colorScheme.onTertiary)
                    Button(onClick = { onCall(sim) }, enabled = enabled, colors = colors, shape = CookieShape, modifier = Modifier.weight(1f).height(64.dp)) {
                        Icon(Icons.Filled.Call, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("${stringResource(R.string.sim_n, sim.slot + 1)} ${flagEmoji(sim.countryIso)}", style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            if (sim.name.isNotBlank()) Text(sim.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        } else {
            Button(onClick = { onCall(sims.firstOrNull()) }, enabled = enabled, shape = CookieShape, modifier = Modifier.fillMaxWidth().height(64.dp)) {
                Icon(Icons.Filled.Call, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.call), style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(Modifier.height(12.dp))
    }
} 
