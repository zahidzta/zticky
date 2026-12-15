package org.zahidzta.project.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.zahidzta.project.ui.theme.AppColors
import org.zahidzta.project.ui.theme.ZtickyTokens

data class SegmentOption(
    val label: String,
    val value: String,
    val enabled: Boolean = true
)

@Composable
fun SegmentedToggle(
    options: List<SegmentOption>,
    selectedValue: String,
    onSelect: (String) -> Unit
) {
    val containerShape = RoundedCornerShape(12.dp)
    val itemShape = RoundedCornerShape(9.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(AppColors.CardBackground)
            .border(ZtickyTokens.HairlineWidth, AppColors.SubtleBorder, containerShape)
            .padding(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option.value == selectedValue
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(itemShape)
                    .background(if (isSelected) AppColors.Accent else Color.Transparent)
                    .clickable(enabled = option.enabled) { onSelect(option.value) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = when {
                        isSelected -> AppColors.OnAccent
                        !option.enabled -> AppColors.TextSecondary.copy(alpha = 0.35f)
                        else -> AppColors.TextSecondary
                    }
                )
            }
        }
    }
}
