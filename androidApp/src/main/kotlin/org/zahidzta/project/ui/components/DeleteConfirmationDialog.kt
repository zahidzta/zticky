package org.zahidzta.project.ui.components

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.zahidzta.project.R
import org.zahidzta.project.ui.theme.AppColors
import org.zahidzta.project.ui.theme.ZtickyTokens

@Composable
fun DeleteConfirmationDialog(
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    TechnicalDialog(
        onDismissRequest = onCancel,
        title = stringResource(R.string.delete_dialog_title),
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(
                    text = stringResource(R.string.delete_dialog_cancel),
                    style = MaterialTheme.typography.labelLarge,
                    color = AppColors.TextSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = ZtickyTokens.ButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.Danger,
                    contentColor = AppColors.OnAccent
                )
            ) {
                Text(
                    text = stringResource(R.string.delete_dialog_confirm),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    ) {
        Text(
            text = stringResource(R.string.delete_dialog_message),
            style = MaterialTheme.typography.bodyMedium,
            color = AppColors.TextSecondary
        )
    }
}
