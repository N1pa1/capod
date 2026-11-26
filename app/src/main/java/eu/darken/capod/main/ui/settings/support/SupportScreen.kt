package eu.darken.capod.main.ui.settings.support

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.ArrowBack
import androidx.compose.material.icons.automirrored.twotone.MenuBook
import androidx.compose.material.icons.twotone.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import eu.darken.capod.R
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.error.ErrorEventHandler
import eu.darken.capod.common.navigation.NavigationEventHandler
import eu.darken.capod.common.settings.SettingsBaseItem
import eu.darken.capod.common.settings.SettingsCategoryHeader

@Composable
fun SupportScreenHost(vm: SupportViewModel = hiltViewModel()) {
    ErrorEventHandler(vm)
    NavigationEventHandler(vm)

    SupportScreen(
        onNavigateUp = { vm.navUp() },
        onContactDeveloper = { vm.goToContactSupport() },
        onDiscord = { vm.openUrl("https://discord.gg/rrxxng35jq") },
        onIssueTracker = { vm.openUrl("https://github.com/d4rken-org/capod/issues") },
        onWiki = { vm.openUrl("https://github.com/d4rken-org/capod/wiki") },
        onTroubleShooter = { vm.goToTroubleShooter() },
    )
}

@Composable
fun SupportScreen(
    onNavigateUp: () -> Unit,
    onContactDeveloper: () -> Unit,
    onDiscord: () -> Unit,
    onIssueTracker: () -> Unit,
    onWiki: () -> Unit,
    onTroubleShooter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.settings_support_label)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.TwoTone.ArrowBack,
                            contentDescription = null,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding,
        ) {
            item {
                SettingsBaseItem(
                    title = stringResource(R.string.troubleshooter_title),
                    subtitle = stringResource(R.string.troubleshooter_summary),
                    icon = Icons.TwoTone.Settings,
                    onClick = onTroubleShooter,
                )
            }
            item {
                SettingsCategoryHeader(text = stringResource(R.string.settings_category_gethelp_label))
            }
            item {
                SettingsBaseItem(
                    title = stringResource(R.string.settings_wiki_label),
                    subtitle = stringResource(R.string.settings_wiki_description),
                    icon = Icons.AutoMirrored.TwoTone.MenuBook,
                    onClick = onWiki,
                )
            }
            item {
                SettingsBaseItem(
                    title = stringResource(R.string.issue_tracker_label),
                    subtitle = stringResource(R.string.issue_tracker_description),
                    iconPainter = painterResource(R.drawable.ic_github_onsurface),
                    onClick = onIssueTracker,
                )
            }
            item {
                SettingsBaseItem(
                    title = stringResource(R.string.discord_label),
                    subtitle = stringResource(R.string.discord_description),
                    iconPainter = painterResource(R.drawable.ic_discord_onsurface),
                    onClick = onDiscord,
                )
            }
            item {
                SettingsBaseItem(
                    title = stringResource(R.string.support_contact_label),
                    subtitle = stringResource(R.string.support_contact_desc),
                    iconPainter = painterResource(R.drawable.ic_contact_support_24),
                    onClick = onContactDeveloper,
                )
            }
        }
    }
}

@Preview2
@Composable
private fun SupportScreenPreview() = PreviewWrapper {
    SupportScreen(
        onNavigateUp = {},
        onContactDeveloper = {},
        onDiscord = {},
        onIssueTracker = {},
        onWiki = {},
        onTroubleShooter = {},
    )
}
