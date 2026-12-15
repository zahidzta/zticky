package org.zahidzta.project.ui.wallpaperform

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.zahidzta.project.R
import org.zahidzta.project.data.local.entity.WallpaperPosition
import org.zahidzta.project.ui.components.CalendarConnectButton
import org.zahidzta.project.ui.components.ColorCustomizationPanel
import org.zahidzta.project.ui.components.FontOptionCard
import org.zahidzta.project.ui.components.NoteStylePreviewBox
import org.zahidzta.project.ui.components.NoteStyleSelector
import org.zahidzta.project.ui.components.PositionGridSelector
import org.zahidzta.project.ui.components.SegmentOption
import org.zahidzta.project.ui.components.SegmentedToggle
import org.zahidzta.project.ui.components.TechnicalCircleIconButton
import org.zahidzta.project.ui.components.TechnicalDivider
import org.zahidzta.project.ui.components.TechnicalFormBottomBar
import org.zahidzta.project.ui.components.TechnicalSectionLabel
import org.zahidzta.project.ui.components.TechnicalTextFieldColors
import org.zahidzta.project.ui.components.TechnicalTextSizeControl
import org.zahidzta.project.ui.components.TechnicalTopBar
import org.zahidzta.project.ui.components.WallpaperPreviewDialog
import org.zahidzta.project.ui.theme.AppColors
import org.zahidzta.project.ui.theme.ZtickyTokens

private val sampleFonts = listOf("Default", "Serif", "Monospace", "Cursive")

private fun resolvePreviewFontFamily(label: String): FontFamily = when (label) {
    "Serif" -> FontFamily.Serif
    "Monospace" -> FontFamily.Monospace
    "Cursive" -> FontFamily.Cursive
    else -> FontFamily.SansSerif
}

@Composable
fun WallpaperFormScreen(
    viewModel: WallpaperFormViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val previewBitmap by viewModel.previewBitmap.collectAsState()
    val tasks = viewModel.tasks
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onBack()
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearErrorMessage()
        }
    }

    if (uiState.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AppColors.Accent, strokeWidth = 2.dp)
        }
        return
    }

    Scaffold(
        containerColor = AppColors.Background,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = ZtickyTokens.CardShape,
                    containerColor = AppColors.CardBackgroundAlt,
                    contentColor = AppColors.TextPrimary
                )
            }
        },
        topBar = {
            TechnicalTopBar(
                title = stringResource(R.string.wallpaper_form_title),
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
                    stringResource(R.string.wallpaper_form_set_wallpaper)
                },
                onCancel = onBack,
                onPrimary = { viewModel.requestPreview() }
            )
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
                valueRange = 10f..32f,
                onValueChange = { viewModel.updateTextSize(it) }
            )

            Spacer(Modifier.height(16.dp))
            TechnicalDivider()
            Spacer(Modifier.height(16.dp))

            TechnicalSectionLabel(stringResource(R.string.preview_live_label))
            Spacer(Modifier.height(10.dp))
            val previewFont = resolvePreviewFontFamily(uiState.fontFamily)
            val previewInk = Color(uiState.textColor)
            val previewTitle = uiState.title.trim().ifBlank { stringResource(R.string.widget_preview_title) }
            val previewItems = tasks.map { it.text.trim() }.filter { it.isNotBlank() }.ifEmpty {
                listOf(
                    stringResource(R.string.widget_preview_item_1),
                    stringResource(R.string.widget_preview_item_2)
                )
            }
            val titleSp = (uiState.textSize + 4f).sp
            val titleLineHeight = (uiState.textSize + 8f).sp
            val bodySp = uiState.textSize.sp
            val bodyLineHeight = (uiState.textSize + 4f).sp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp)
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
                    previewItems.take(3).forEach { line ->
                        Text(
                            text = "•  $line",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = previewFont,
                                fontSize = bodySp,
                                lineHeight = bodyLineHeight
                            ),
                            color = previewInk.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            TechnicalDivider()
            Spacer(Modifier.height(16.dp))

            TechnicalSectionLabel(stringResource(R.string.style_postit_header))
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
                onPageBackgroundChange = { viewModel.updatePageBackgroundColor(it) },
                onNoteColorChange = { viewModel.updateNoteColor(it) },
                onTextColorChange = { viewModel.updateTextColor(it) }
            )

            Spacer(Modifier.height(20.dp))
            TechnicalDivider()
            Spacer(Modifier.height(16.dp))

            TechnicalSectionLabel(stringResource(R.string.wallpaper_form_screen_position))
            Spacer(Modifier.height(10.dp))
            PositionGridSelector(
                selected = uiState.stickyNotePosition,
                onSelect = { viewModel.updateStickyNotePosition(it) }
            )

            Spacer(Modifier.height(20.dp))
            TechnicalDivider()
            Spacer(Modifier.height(16.dp))

            TechnicalSectionLabel(stringResource(R.string.wallpaper_form_location))
            Spacer(Modifier.height(10.dp))
            SegmentedToggle(
                options = WallpaperPosition.entries.map { position ->
                    SegmentOption(positionLabel(position), position.name)
                },
                selectedValue = uiState.position.name,
                onSelect = { viewModel.updatePosition(WallpaperPosition.valueOf(it)) }
            )

            Spacer(Modifier.height(28.dp))
        }
    }

    previewBitmap?.let { bitmap ->
        WallpaperPreviewDialog(
            bitmap = bitmap,
            onConfirm = { viewModel.confirmSave() },
            onCancel = { viewModel.cancelPreview() }
        )
    }
}

@Composable
private fun positionLabel(position: WallpaperPosition): String = when (position) {
    WallpaperPosition.LOCK_SCREEN -> stringResource(R.string.wallpaper_form_location_lock)
    WallpaperPosition.HOME_SCREEN -> stringResource(R.string.wallpaper_form_location_home)
    WallpaperPosition.BOTH -> stringResource(R.string.wallpaper_form_location_both)
}
