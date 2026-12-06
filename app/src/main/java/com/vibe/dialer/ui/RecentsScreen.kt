package com.vibe.dialer.ui

import android.provider.CallLog
import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vibe.dialer.R
import com.vibe.dialer.data.CallEntry
import com.vibe.dialer.data.PhoneRegion

@Composable
fun RecentsScreen(
    calls: List<CallEntry>,
    hasPermission: Boolean,
    home: String,
    onGrant: () -> Unit,
    onCall: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ctx = LocalContext.current
    if (!hasPermission) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            PermissionCard(onGrant)
        }
        return
    }
    if (calls.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                stringResource(R.string.recents_empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    LazyColumn(modifier.fillMaxSize()) {
        items(calls) { call ->
            val iso = remember(call.number, home) { PhoneRegion.regionOf(call.number, home) }
            val missed = call.type == CallLog.Calls.MISSED_TYPE
            val typeLabel = when (call.type) {
                CallLog.Calls.INCOMING_TYPE -> stringResource(R.string.call_incoming)
                CallLog.Calls.OUTGOING_TYPE -> stringResource(R.string.call_outgoing)
                CallLog.Calls.MISSED_TYPE -> stringResource(R.string.call_missed)
                else -> stringResource(R.string.call_other)
            }
            val whenText = DateUtils.formatDateTime(
                ctx, call.date,
                DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_ALL,
            )
            val title = call.name?.takeIf { it.isNotBlank() }
                ?: call.number.ifBlank { stringResource(R.string.unknown_number) }
            ListItem(
                modifier = Modifier.clickable(enabled = call.number.isNotBlank()) { onCall(call.number) },
                leadingContent = { FlagBadge(iso) },
                headlineContent = { Text(title, maxLines = 1) },
                supportingContent = {
                    Text(
                        "$typeLabel · $whenText",
                        color = if (missed) MaterialTheme.colorScheme.error else Color.Unspecified,
                    )
                },
                trailingContent = {
                    if (call.number.isNotBlank()) {
                        IconButton(onClick = { onCall(call.number) }) {
                            Icon(Icons.Filled.Call, contentDescription = stringResource(R.string.call))
                        }
                    }
                },
            )
        }
    }
} 
