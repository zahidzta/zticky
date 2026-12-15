package org.zahidzta.project.ui.widgetform

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.zahidzta.project.R
import org.zahidzta.project.data.local.entity.WidgetContentType
import org.zahidzta.project.ui.components.CalendarConnectButton
import org.zahidzta.project.ui.components.ColorCustomizationPanel
import org.zahidzta.project.ui.components.FontOptionCard
import org.zahidzta.project.ui.components.NoteStylePreviewBox
import org.zahidzta.project.ui.components.NoteStyleSelector
import org.zahidzta.project.ui.components.SegmentOption
import org.zahidzta.project.ui.components.SegmentedToggle
import org.zahidzta.project.ui.components.TechnicalCheckbox
import org.zahidzta.project.ui.components.TechnicalCircleIconButton
import org.zahidzta.project.ui.components.TechnicalDivider
import org.zahidzta.project.ui.components.TechnicalFormBottomBar
import org.zahidzta.project.ui.components.TechnicalSectionLabel
import org.zahidzta.project.ui.components.TechnicalTextFieldColors
import org.zahidzta.project.ui.components.TechnicalTextSizeControl
import org.zahidzta.project.ui.components.TechnicalTopBar
import org.zahidzta.project.ui.theme.AppColors
import org.zahidzta.project.ui.theme.ZtickyTokens

private val sampleFonts = listOf("Default", "Serif", "Monospace")

private fun resolveWidgetPreviewFont(label: String): FontFamily = when (label) {
    "Serif" -> FontFamily.Serif
    "Monospace" -> FontFamily.Monospace
    else -> FontFamily.SansSerif
}

@Composable
fun WidgetFormScreen(
    viewModel: WidgetFormViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val tasks = viewModel.tasks
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            val shouldExit = uiState.exitAfterError
            snackbarHostState.showSnackbar(it)
            viewModel.clearErrorMessage()
            if (shouldExit) onBack()
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onBack()
    }

    if (uiState.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AppColors.Accent, strokeWidth = 2.dp)
        }
        return
    }

    Scaffold(
        containerColor = AppColors.Background,
        topBar = {
            TechnicalTopBar(
                title = stringResource(R.string.widget_form_title),
                onBack = onBack,
                backContentDescription = stringResource(R.string.wallpaper_form_back)
            )
        },
        bottomBar = {
            val isEditing = uiState.isEditing
            TechnicalFormBottomBar(
                isEditing = isEditing,
                cancelText = stringResource(R.string.wallpaper_form_cancel),
                primaryText = if (isEditing) {
                    stringResource(R.string.wallpaper_form_update)
                } else {
                    stringResource(R.string.widget_form_create)
                },
                onCancel = onBack,
                onPrimary = { viewModel.save() }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = ZtickyTokens.CardShape,
                    containerColor = AppColors.CardBackgroundAlt,
                    contentColor = AppColors.TextPrimary
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(8.dp))

            CalendarConnectButton(
                isConnected = uiState.isCalendarConnected,
                onConnect = { viewModel.connectCalendar() },
                onDisconnect = { viewModel.disconnectCalendar() }
            )

            Spacer(Modifier.height(20.dp))

            TechnicalSectionLabel(stringResource(R.string.wallpaper_form_field_title))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = uiState.title,
                onValueChange = { viewModel.updateTitle(it) },
                placeholder = {
                    Text(
                        text = stringResource(R.string.wallpaper_form_field_title),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.TextSecondary
                    )
                },
                singleLine = true,
                shape = ZtickyTokens.FieldShape,
                colors = TechnicalTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            TechnicalSectionLabel(stringResource(R.string.widget_form_content_type))
            Spacer(Modifier.height(10.dp))
            SegmentedToggle(
                options = listOf(
                    SegmentOption(stringResource(R.string.widget_form_list), WidgetContentType.LISTA.name),
                    SegmentOption(
                        stringResource(R.string.widget_form_checklist),
                        WidgetContentType.CHECKLIST.name
                    )
                ),
                selectedValue = uiState.contentType.name,
                onSelect = { viewModel.updateContentType(WidgetContentType.valueOf(it)) }
            )

            Spacer(Modifier.height(20.dp))

            TechnicalSectionLabel(
                text = stringResource(R.string.wallpaper_form_items),
                trailingText = tasks.size.toString()
            )
            Spacer(Modifier.height(8.dp))

            tasks.forEachIndexed { index, task ->
                key(task.uid) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (uiState.contentType == WidgetContentType.CHECKLIST) {
                            TechnicalCheckbox(
                                checked = task.completed,
                                onCheckedChange = { viewModel.toggleTaskCompleted(index) }
                            )
                            Spacer(Modifier.width(10.dp))
                        }
                        OutlinedTextField(
                            value = task.text,
                            onValueChange = { viewModel.updateTask(index, it) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = ZtickyTokens.FieldShape,
                            colors = TechnicalTextFieldColors()
                        )
                        Spacer(Modifier.width(4.dp))
                        TechnicalCircleIconButton(
                            onClick = { viewModel.moveTaskUp(index) },
                            enabled = index > 0,
                            contentDescription = stringResource(R.string.wallpaper_form_move_up),
                            icon = Icons.Rounded.KeyboardArrowUp,
                            size = 32.dp,
                            iconSize = 18.dp
                        )
                        TechnicalCircleIconButton(
                            onClick = { viewModel.moveTaskDown(index) },
                            enabled = index < tasks.size - 1,
                            contentDescription = stringResource(R.string.wallpaper_form_move_down),
                            icon = Icons.Rounded.KeyboardArrowDown,
                            size = 32.dp,
                            iconSize = 18.dp
                        )
                        TechnicalCircleIconButton(
                            onClick = { viewModel.removeTask(index) },
                            contentDescription = stringResource(R.string.wallpaper_form_delete_task),
                            icon = Icons.Outlined.Delete,
                            tint = AppColors.Danger,
                            size = 32.dp,
                            iconSize = 18.dp
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.wallpaper_form_add_item),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.Accent,
                modifier = Modifier
                    .clickable { viewModel.addTask() }
                    .padding(vertical = 8.dp)
            )

            Spacer(Modifier.height(12.dp))
            TechnicalDivider()
            Spacer(Modifier.height(20.dp))

            TechnicalSectionLabel(stringResource(R.string.widget_form_style))
            Spacer(Modifier.height(12.dp))

            TechnicalSectionLabel(stringResource(R.string.wallpaper_form_fonts))
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(sampleFonts) { font ->
                    FontOptionCard(
                        label = font,
                        selected = uiState.fontFamily == font,
                        onClick = { viewModel.updateFontFamily(font) }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            TechnicalDivider()
            Spacer(Modifier.height(16.dp))

            TechnicalSectionLabel(stringResource(R.string.wallpaper_form_size, uiState.textSize.toInt()))
            Spacer(Modifier.height(10.dp))
            TechnicalTextSizeControl(
                value = uiState.textSize,
                valueRange = 12f..24f,
                onValueChange = { viewModel.updateTextSize(it) }
            )

            Spacer(Modifier.height(16.dp))
            TechnicalDivider()
            Spacer(Modifier.height(16.dp))

            TechnicalSectionLabel(stringResource(R.string.preview_live_label))
            Spacer(Modifier.height(10.dp))
            val previewFont = resolveWidgetPreviewFont(uiState.fontFamily)
            val previewInk = Color(uiState.textColor)
            val isChecklist = uiState.contentType == WidgetContentType.CHECKLIST
            val previewTitle = uiState.title.trim().ifBlank { stringResource(R.string.widget_preview_title) }
            val previewItems = tasks.filter { it.text.isNotBlank() }.ifEmpty {
                listOf(
                    TaskUiItem(text = stringResource(R.string.widget_preview_item_1), completed = false),
                    TaskUiItem(text = stringResource(R.string.widget_preview_item_2), completed = true)
                )
            }
            val titleSp = (uiState.textSize + 2f).sp
            val titleLineHeight = (uiState.textSize + 6f).sp
            val bodyBase = (uiState.textSize - 1f).coerceAtLeast(12f)
            val bodySp = bodyBase.sp
            val bodyLineHeight = (bodyBase + 4f).sp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(ZtickyTokens.CardShape)
                    .border(ZtickyTokens.HairlineWidth, AppColors.SubtleBorder, ZtickyTokens.CardShape)
            ) {
                NoteStylePreviewBox(
                    pageBackgroundColor = uiState.pageBackgroundColor,
                    noteColor = uiState.noteColor,
                    textColor = uiState.textColor,
                    noteStyle = uiState.noteStyle,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = previewTitle,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = previewFont,
                            fontSize = titleSp,
                            lineHeight = titleLineHeight
                        ),
                        color = previewInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    previewItems.take(3).forEach { item ->
                        val prefix = when {
                            !isChecklist -> "•"
                            item.completed -> "☑"
                            else -> "☐"
                        }
                        Text(
                            text = "$prefix ${item.text.trim()}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = previewFont,
                                fontSize = bodySp,
                                lineHeight = bodyLineHeight,
                                textDecoration = if (isChecklist && item.completed) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (isChecklist && item.completed) {
                                previewInk.copy(alpha = 0.55f)
                            } else {
                                previewInk.copy(alpha = 0.88f)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            TechnicalDivider()
            Spacer(Modifier.height(16.dp))

            TechnicalSectionLabel(stringResource(R.string.style_widget_design_header))
            Spacer(Modifier.height(10.dp))
            NoteStyleSelector(
                selectedStyle = uiState.noteStyle,
                pageBackgroundColor = uiState.pageBackgroundColor,
                noteColor = uiState.noteColor,
                textColor = uiState.textColor,
                onSelectStyle = { viewModel.updateNoteStyle(it) }
            )

            Spacer(Modifier.height(20.dp))
            TechnicalDivider()
            Spacer(Modifier.height(16.dp))

            TechnicalSectionLabel(stringResource(R.string.style_colors_header))
            Spacer(Modifier.height(10.dp))
            ColorCustomizationPanel(
                pageBackgroundColor = uiState.pageBackgroundColor,
                noteColor = uiState.noteColor,
                textColor = uiState.textColor,
                allowTransparentBackground = true,
                onPageBackgroundChange = { viewModel.updatePageBackgroundColor(it) },
                onNoteColorChange = { viewModel.updateNoteColor(it) },
                onTextColorChange = { viewModel.updateTextColor(it) }
            )

            Spacer(Modifier.height(28.dp))
        }
    }
}
