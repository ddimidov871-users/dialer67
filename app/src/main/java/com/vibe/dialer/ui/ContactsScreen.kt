package com.vibe.dialer.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vibe.dialer.R
import com.vibe.dialer.data.ContactEntry
import com.vibe.dialer.data.PhoneRegion

@Composable
fun ContactsScreen(
    contacts: List<ContactEntry>,
    hasPermission: Boolean,
    home: String,
    onGrant: () -> Unit,
    onCall: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!hasPermission) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            PermissionCard(onGrant)
        }
        return
    }
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(contacts, query) {
        if (query.isBlank()) contacts
        else contacts.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.number.filter { c -> c.isDigit() }.contains(query.filter { c -> c.isDigit() }.ifEmpty { "\u0000" })
        }
    }
    Column(modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            placeholder = { Text(stringResource(R.string.search_contacts)) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    stringResource(R.string.contacts_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(filtered) { c ->
                    val iso = remember(c.number, home) { PhoneRegion.regionOf(c.number, home) }
                    ListItem(
                        modifier = Modifier.clickable { onCall(c.number) },
                        leadingContent = { FlagBadge(iso) },
                        headlineContent = { Text(c.name.ifBlank { c.number }, maxLines = 1) },
                        supportingContent = { Text(c.number, maxLines = 1) },
                        trailingContent = {
                            IconButton(onClick = { onCall(c.number) }) {
                                Icon(Icons.Filled.Call, contentDescription = stringResource(R.string.call))
                            }
                        },
                    )
                }
            }
        }
    }
} 
