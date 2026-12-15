package com.vibe.dialer.ui

import android.app.LocaleManager
import android.os.LocaleList
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vibe.dialer.R
import com.vibe.dialer.data.SimInfo
import com.vibe.dialer.data.flagEmoji

@Composable
fun SettingsScreen(
    sims: List<SimInfo>,
    hasPermission: Boolean,
    onGrant: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ctx = LocalContext.current
    val lm = remember { ctx.getSystemService(LocaleManager::class.java) }
    var selected by remember {
        val cur = lm.applicationLocales
        mutableStateOf(if (cur.isEmpty) "" else cur[0].language)
    }

    val options = listOf(
        "" to stringResource(R.string.lang_system),
        "ru" to stringResource(R.string.lang_ru),
        "en" to stringResource(R.string.lang_en),
        "uk" to stringResource(R.string.lang_uk),
    )

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        if (!hasPermission) PermissionCard(onGrant)

        Text(
            stringResource(R.string.settings_language),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        options.forEach { (tag, label) ->
            ListItem(
                modifier = Modifier.clickable {
                    selected = tag
                    lm.applicationLocales =
                        if (tag.isEmpty()) LocaleList.getEmptyLocaleList()
                        else LocaleList.forLanguageTags(tag)
                },
                headlineContent = { Text(label) },
                trailingContent = { RadioButton(selected = selected == tag, onClick = null) },
            )
        }

        Text(
            stringResource(R.string.settings_sims),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        if (sims.isEmpty()) {
            ListItem(headlineContent = { Text(stringResource(R.string.sim_none)) })
        } else {
            sims.forEach { sim ->
                ListItem(
                    leadingContent = { Text(flagEmoji(sim.countryIso), style = MaterialTheme.typography.headlineSmall) },
                    headlineContent = {
                        Text(stringResource(R.string.sim_info, sim.slot + 1, sim.name.ifBlank { "—" }))
                    },
                )
            }
        }
    }
} 
