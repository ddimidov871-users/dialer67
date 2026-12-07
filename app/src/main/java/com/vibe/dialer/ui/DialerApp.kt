package com.vibe.dialer.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.vibe.dialer.R
import com.vibe.dialer.data.CallEntry
import com.vibe.dialer.data.CallHelper
import com.vibe.dialer.data.CallLogRepo
import com.vibe.dialer.data.ContactEntry
import com.vibe.dialer.data.ContactsRepo
import com.vibe.dialer.data.Perms
import com.vibe.dialer.data.SimInfo
import com.vibe.dialer.data.SimRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class Tab(val titleRes: Int, val icon: ImageVector) {
    Dial(R.string.tab_dial, Icons.Filled.Dialpad),
    Recents(R.string.tab_recents, Icons.Filled.History),
    Contacts(R.string.tab_contacts, Icons.Filled.Contacts),
    Settings(R.string.tab_settings, Icons.Filled.Settings),
}

@Composable
fun DialerApp(initialNumber: String) {
    val ctx = LocalContext.current
    var tab by rememberSaveable { mutableStateOf(Tab.Dial) }
    var number by rememberSaveable { mutableStateOf(initialNumber) }
    var permTick by remember { mutableIntStateOf(0) }
    var pendingNumber by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permTick++ }

    LaunchedEffect(Unit) {
        if (!Perms.allGranted(ctx)) launcher.launch(Perms.ALL)
    }

    val sims = remember(permTick) { SimRepo.load(ctx) }
    val home = remember(permTick) { SimRepo.homeRegion(ctx, sims) }
    val hasLog = remember(permTick) { Perms.has(ctx, Manifest.permission.READ_CALL_LOG) }
    val hasContacts = remember(permTick) { Perms.has(ctx, Manifest.permission.READ_CONTACTS) }
    val hasAll = remember(permTick) { Perms.allGranted(ctx) }

    val calls by produceState(emptyList<CallEntry>(), permTick, tab) {
        value = withContext(Dispatchers.IO) { CallLogRepo.load(ctx) }
    }
    val contacts by produceState(emptyList<ContactEntry>(), permTick) {
        value = withContext(Dispatchers.IO) { ContactsRepo.load(ctx) }
    }

    fun grant() = launcher.launch(Perms.ALL)

    fun callWith(n: String, sim: SimInfo?) {
        if (!Perms.has(ctx, Manifest.permission.CALL_PHONE)) {
            grant()
        } else {
            CallHelper.place(ctx, n, sim)
        }
    }

    // Из списков: если SIM несколько, спрашиваем какую
    fun callAsk(n: String) {
        if (sims.size > 1) pendingNumber = n else callWith(n, sims.firstOrNull())
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = null) },
                        label = { Text(stringResource(t.titleRes)) },
                    )
                }
            }
        },
    ) { padding ->
        val mod = Modifier.padding(padding)
        when (tab) {
            Tab.Dial -> DialerScreen(
                number = number,
                onNumber = { number = it },
                sims = sims,
                home = home,
                onCall = { sim -> callWith(number, sim) },
                modifier = mod,
            )
            Tab.Recents -> RecentsScreen(
                calls = calls,
                hasPermission = hasLog,
                home = home,
                onGrant = ::grant,
                onCall = ::callAsk,
                modifier = mod,
            )
            Tab.Contacts -> ContactsScreen(
                contacts = contacts,
                hasPermission = hasContacts,
                home = home,
                onGrant = ::grant,
                onCall = ::callAsk,
                modifier = mod,
            )
            Tab.Settings -> SettingsScreen(
                sims = sims,
                hasPermission = hasAll,
                onGrant = ::grant,
                modifier = mod,
            )
        }
    }

    pendingNumber?.let { n: String ->
        SimPickerDialog(
            sims = sims,
            onPick = { sim: SimInfo ->
                pendingNumber = null
                callWith(n, sim)
            },
            onDismiss = { pendingNumber = null },
        )
    }
} 
