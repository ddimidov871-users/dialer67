package com.vibe.dialer.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.vibe.dialer.data.CallLogEntry
import com.vibe.dialer.data.ContactItem
import com.vibe.dialer.data.DialerRepository

@Composable
fun DialerApp(
    initialPhoneNumber: String = "",
    onPlaceCall: (String) -> Unit,
    onRequestDefaultDialer: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var dialedNumber by remember { mutableStateOf(initialPhoneNumber) }
    var contacts by remember { mutableStateOf<List<ContactItem>>(emptyList()) }
    var callLogs by remember { mutableStateOf<List<CallLogEntry>>(emptyList()) }

    LaunchedEffect(selectedTab) {
        contacts = DialerRepository.loadContacts(context)
        callLogs = DialerRepository.loadCallLogs(context)
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Dialpad, contentDescription = "Набор") },
                    label = { Text("Набор") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.History, contentDescription = "Недавние") },
                    label = { Text("Недавние") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Contacts, contentDescription = "Контакты") },
                    label = { Text("Контакты") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = "Настройки") },
                    label = { Text("Настройки") }
                )
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> DialerScreen(
                modifier = Modifier.padding(innerPadding),
                number = dialedNumber,
                contacts = contacts,
                onNumberChange = { dialedNumber = it },
                onCallClick = { onPlaceCall(dialedNumber) }
            )
            1 -> RecentsScreen(
                modifier = Modifier.padding(innerPadding),
                logs = callLogs,
                onCallNumber = { onPlaceCall(it) }
            )
            2 -> ContactsScreen(
                modifier = Modifier.padding(innerPadding),
                contacts = contacts,
                onCallNumber = { onPlaceCall(it) }
            )
            3 -> SettingsScreen(
                modifier = Modifier.padding(innerPadding),
                onRequestDefaultDialer = onRequestDefaultDialer
            )
        }
    }
}
