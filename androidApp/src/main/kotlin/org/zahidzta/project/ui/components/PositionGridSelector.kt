package org.zahidzta.project.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.zahidzta.project.R
import org.zahidzta.project.data.local.entity.StickyNotePosition
import org.zahidzta.project.ui.theme.AppColors
import org.zahidzta.project.ui.theme.ZtickyTokens

private val gridOrder = listOf(
    StickyNotePosition.TOP_LEFT, StickyNotePosition.TOP_CENTER, StickyNotePosition.TOP_RIGHT,
    StickyNotePosition.CENTER_LEFT, StickyNotePosition.CENTER, StickyNotePosition.CENTER_RIGHT,
    StickyNotePosition.BOTTOM_LEFT, StickyNotePosition.BOTTOM_CENTER, StickyNotePosition.BOTTOM_RIGHT
)

private fun positionLabelRes(position: StickyNotePosition): Int = when (position) {
    StickyNotePosition.TOP_LEFT -> R.string.position_top_left
    StickyNotePosition.TOP_CENTER -> R.string.position_top_center
    StickyNotePosition.TOP_RIGHT -> R.string.position_top_right
    StickyNotePosition.CENTER_LEFT -> R.string.position_center_left
    StickyNotePosition.CENTER -> R.string.position_center
    StickyNotePosition.CENTER_RIGHT -> R.string.position_center_right
    StickyNotePosition.BOTTOM_LEFT -> R.string.position_bottom_left
    StickyNotePosition.BOTTOM_CENTER -> R.string.position_bottom_center
    StickyNotePosition.BOTTOM_RIGHT -> R.string.position_bottom_right
}

@Composable
fun PositionGridSelector(
    selected: StickyNotePosition,
    onSelect: (StickyNotePosition) -> Unit
) {
    Column(
        modifier = Modifier
            .size(148.dp)
            .clip(ZtickyTokens.CardShape)
            .background(AppColors.CardBackground)
            .border(ZtickyTokens.HairlineWidth, AppColors.SubtleBorder, ZtickyTokens.CardShape)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        gridOrder.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { position ->
                    val isSelected = position == selected
                    val positionLabel = stringResource(positionLabelRes(position))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(ZtickyTokens.GridCellShape)
                            .background(
                                if (isSelected) AppColors.Accent else AppColors.CardBackgroundAlt
                            )
                            .semantics {
                                contentDescription = positionLabel
                                this.selected = isSelected
                            }
                            .clickable { onSelect(position) }
                    )
                }
            }
        }
    }
}
