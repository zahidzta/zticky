package org.zahidzta.project.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.Flow
import org.zahidzta.project.R
import org.zahidzta.project.data.local.entity.NoteEntity
import org.zahidzta.project.data.local.entity.TaskItemEntity
import org.zahidzta.project.data.local.entity.WidgetContentType
import org.zahidzta.project.ui.components.NoteStylePreviewBox
import org.zahidzta.project.ui.components.TechnicalCircleIconButton
import org.zahidzta.project.ui.theme.AppColors
import org.zahidzta.project.ui.theme.ZtickyTokens

@Composable
fun WidgetPreviewCard(
    note: NoteEntity,
    tasksFlow: Flow<List<TaskItemEntity>>,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSet: () -> Unit
) {
    val tasks by tasksFlow.collectAsState(initial = emptyList())
    val isChecklist = note.widgetContentType == WidgetContentType.CHECKLIST
    val inkColor = Color(note.textColor)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ZtickyTokens.CardShape)
            .background(AppColors.CardBackground)
            .border(ZtickyTokens.HairlineWidth, AppColors.SubtleBorder, ZtickyTokens.CardShape)
            .clickable { onEdit() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
        ) {
            NoteStylePreviewBox(
                pageBackgroundColor = note.pageBackgroundColor,
                noteColor = note.noteColor,
                textColor = note.textColor,
                noteStyle = note.noteStyle,
                modifier = Modifier.fillMaxWidth().height(132.dp)
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = inkColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 36.dp)
                )
                Spacer(Modifier.height(5.dp))
                tasks.take(4).forEach { task ->
                    val prefix = when {
                        !isChecklist -> "•"
                        task.isCompleted -> "☑"
                        else -> "☐"
                    }
                    Text(
                        text = "$prefix ${task.text}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            textDecoration = if (isChecklist && task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (isChecklist && task.isCompleted) {
                            inkColor.copy(alpha = 0.5f)
                        } else {
                            inkColor.copy(alpha = 0.88f)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.FormatListBulleted,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = tasks.size.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TechnicalCircleIconButton(
                    onClick = onEdit,
                    contentDescription = stringResource(R.string.dashboard_action_edit),
                    icon = Icons.Outlined.Edit,
                    tint = AppColors.TextSecondary,
                    size = 30.dp,
                    iconSize = 17.dp
                )
                TechnicalCircleIconButton(
                    onClick = onDelete,
                    contentDescription = stringResource(R.string.dashboard_action_delete),
                    icon = Icons.Outlined.Delete,
                    tint = AppColors.Danger,
                    size = 30.dp,
                    iconSize = 17.dp
                )
            }

            Spacer(Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(ZtickyTokens.ButtonShape)
                    .background(AppColors.AccentSurface)
                    .border(1.5.dp, AppColors.Accent, ZtickyTokens.ButtonShape)
                    .clickable { onSet() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.dashboard_action_set),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.Accent,
                    maxLines = 1
                )
            }
        }
    }
}
