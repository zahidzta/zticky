package org.zahidzta.project.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.zahidzta.project.BuildConfig
import org.zahidzta.project.R
import org.zahidzta.project.ui.components.TechnicalDialog
import org.zahidzta.project.ui.components.TechnicalRadioOptionRow
import org.zahidzta.project.ui.components.TechnicalSectionLabel
import org.zahidzta.project.ui.components.TechnicalTopBar
import org.zahidzta.project.ui.theme.AppColors
import org.zahidzta.project.ui.theme.ThemeMode
import org.zahidzta.project.ui.theme.ZtickyTokens

private const val DEVELOPER_GITHUB_URL = "https://github.com/zahidzta"
private const val REPO_GITHUB_URL = "https://github.com/zahidzta/zticky"

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val themeMode by viewModel.themeMode.collectAsState()
    val uriHandler = LocalUriHandler.current
    var showThemeDialog by remember { mutableStateOf(false) }
    var currentLanguage by remember { mutableStateOf(LanguageManager.currentLanguage()) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showDeveloperDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = AppColors.Background,
        topBar = {
            TechnicalTopBar(
                title = stringResource(R.string.settings_title),
                onBack = onBack,
                backContentDescription = stringResource(R.string.settings_back)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp)
        ) {
            TechnicalSectionLabel(
                text = stringResource(R.string.settings_section_preferences),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            SettingsRow(
                icon = Icons.Outlined.Language,
                title = stringResource(R.string.settings_language),
                value = stringResource(currentLanguage.labelRes),
                onClick = { showLanguageDialog = true }
            )

            SettingsRow(
                icon = Icons.Outlined.DarkMode,
                title = stringResource(R.string.settings_theme),
                value = stringResource(themeMode.labelRes),
                onClick = { showThemeDialog = true }
            )

            Spacer(Modifier.height(20.dp))

            TechnicalSectionLabel(
                text = stringResource(R.string.settings_section_about),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            SettingsRow(
                icon = Icons.Outlined.Info,
                title = stringResource(R.string.settings_developer_info),
                value = null,
                onClick = { showDeveloperDialog = true }
            )

            SettingsRow(
                icon = Icons.Outlined.Verified,
                title = stringResource(R.string.settings_version),
                value = "${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                clickable = false,
                onClick = {}
            )
        }

        if (showLanguageDialog) {
            TechnicalDialog(
                onDismissRequest = { showLanguageDialog = false },
                title = stringResource(R.string.settings_choose_language),
                confirmButton = {
                    TextButton(onClick = { showLanguageDialog = false }) {
                        Text(
                            text = stringResource(R.string.settings_close),
                            style = MaterialTheme.typography.labelLarge,
                            color = AppColors.Accent
                        )
                    }
                }
            ) {
                AppLanguage.entries.forEach { language ->
                    TechnicalRadioOptionRow(
                        label = stringResource(language.labelRes),
                        selected = currentLanguage == language,
                        onClick = {
                            LanguageManager.setLanguage(language)
                            currentLanguage = language
                            showLanguageDialog = false
                        }
                    )
                }
            }
        }

        if (showThemeDialog) {
            TechnicalDialog(
                onDismissRequest = { showThemeDialog = false },
                title = stringResource(R.string.settings_choose_theme),
                confirmButton = {
                    TextButton(onClick = { showThemeDialog = false }) {
                        Text(
                            text = stringResource(R.string.settings_close),
                            style = MaterialTheme.typography.labelLarge,
                            color = AppColors.Accent
                        )
                    }
                }
            ) {
                ThemeMode.entries.forEach { mode ->
                    TechnicalRadioOptionRow(
                        label = stringResource(mode.labelRes),
                        selected = themeMode == mode,
                        onClick = {
                            viewModel.setThemeMode(mode)
                            showThemeDialog = false
                        }
                    )
                }
            }
        }

        if (showDeveloperDialog) {
            TechnicalDialog(
                onDismissRequest = { showDeveloperDialog = false },
                title = stringResource(R.string.settings_developer_dialog_title),
                confirmButton = {
                    TextButton(onClick = { showDeveloperDialog = false }) {
                        Text(
                            text = stringResource(R.string.settings_close),
                            style = MaterialTheme.typography.labelLarge,
                            color = AppColors.Accent
                        )
                    }
                }
            ) {
                Text(
                    text = stringResource(R.string.settings_developer_dialog_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.settings_developer_open_source),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.TextSecondary
                )
                Spacer(Modifier.height(14.dp))
                DeveloperLinkRow(
                    label = stringResource(R.string.settings_developer_github_label),
                    value = stringResource(R.string.settings_developer_github_handle),
                    onClick = { runCatching { uriHandler.openUri(DEVELOPER_GITHUB_URL) } }
                )
                Spacer(Modifier.height(8.dp))
                DeveloperLinkRow(
                    label = stringResource(R.string.settings_developer_repo_label),
                    value = stringResource(R.string.settings_developer_repo_value),
                    onClick = { runCatching { uriHandler.openUri(REPO_GITHUB_URL) } }
                )
            }
        }
    }
}

@Composable
private fun DeveloperLinkRow(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = ZtickyTokens.TileShape,
        color = AppColors.CardBackgroundAlt,
        border = BorderStroke(ZtickyTokens.HairlineWidth, AppColors.SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = AppColors.TextSecondary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = AppColors.Accent
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = null,
                tint = AppColors.Accent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    value: String?,
    clickable: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = clickable, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppColors.TextPrimary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = AppColors.TextPrimary
            )
            value?.let {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.TextSecondary
                )
            }
        }
    }
}
