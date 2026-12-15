package org.zahidzta.project.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.zahidzta.project.R
import org.zahidzta.project.ui.theme.AppColors
import org.zahidzta.project.ui.theme.ZtickyTokens

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun CalendarConnectButton(
    isConnected: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    val context = LocalContext.current
    var showRationale by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onConnect()
        } else {
            val activity = context.findActivity()
            val canAskAgain = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.READ_CALENDAR)
            if (!canAskAgain) {
                showSettingsDialog = true
            }
        }
    }

    fun handleClick() {
        if (isConnected) {
            onDisconnect()
            return
        }

        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            onConnect()
        } else {
            showRationale = true
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ZtickyTokens.CardShape)
            .background(AppColors.CardBackground)
            .border(
                width = ZtickyTokens.HairlineWidth,
                color = AppColors.SubtleBorder,
                shape = ZtickyTokens.CardShape
            )
            .clickable { handleClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.DateRange,
            contentDescription = null,
            tint = if (isConnected) AppColors.Accent else AppColors.TextPrimary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = if (isConnected) {
                stringResource(R.string.wallpaper_form_calendar_connected)
            } else {
                stringResource(R.string.wallpaper_form_connect_calendar)
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = AppColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        TechnicalPillSwitch(
            checked = isConnected,
            onCheckedChange = { handleClick() }
        )
    }

    if (showRationale) {
        TechnicalDialog(
            onDismissRequest = { showRationale = false },
            title = stringResource(R.string.calendar_permission_title),
            dismissButton = {
                TextButton(onClick = { showRationale = false }) {
                    Text(
                        text = stringResource(R.string.calendar_permission_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        color = AppColors.TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRationale = false
                        permissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                    },
                    shape = ZtickyTokens.ButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Accent,
                        contentColor = AppColors.OnAccent
                    )
                ) {
                    Text(
                        text = stringResource(R.string.calendar_permission_continue),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        ) {
            Text(
                text = stringResource(R.string.calendar_permission_message),
                style = MaterialTheme.typography.bodyMedium,
                color = AppColors.TextSecondary
            )
        }
    }

    if (showSettingsDialog) {
        TechnicalDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = stringResource(R.string.calendar_permission_denied_title),
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text(
                        text = stringResource(R.string.calendar_permission_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        color = AppColors.TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSettingsDialog = false
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        context.startActivity(intent)
                    },
                    shape = ZtickyTokens.ButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Accent,
                        contentColor = AppColors.OnAccent
                    )
                ) {
                    Text(
                        text = stringResource(R.string.calendar_open_settings),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        ) {
            Text(
                text = stringResource(R.string.calendar_permission_denied_message),
                style = MaterialTheme.typography.bodyMedium,
                color = AppColors.TextSecondary
            )
        }
    }
}
