package org.zahidzta.project.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.zahidzta.project.R
import org.zahidzta.project.data.local.entity.NoteStyle
import org.zahidzta.project.ui.theme.AppColors
import org.zahidzta.project.ui.theme.ZtickyTokens

@Composable
fun noteStyleLabel(style: NoteStyle): String = when (style) {
    NoteStyle.CLASSIC -> stringResource(R.string.note_style_classic)
    NoteStyle.ROUNDED -> stringResource(R.string.note_style_rounded)
    NoteStyle.FOLDED -> stringResource(R.string.note_style_folded)
    NoteStyle.TAPED -> stringResource(R.string.note_style_taped)
    NoteStyle.PINNED -> stringResource(R.string.note_style_pinned)
    NoteStyle.HEADER_CARD -> stringResource(R.string.note_style_header_card)
    NoteStyle.LINED -> stringResource(R.string.note_style_lined)
    NoteStyle.OUTLINED -> stringResource(R.string.note_style_outlined)
    NoteStyle.SQUARE -> stringResource(R.string.note_style_square)
}

@Composable
fun NoteStylePreviewBox(
    pageBackgroundColor: Long,
    noteColor: Long,
    textColor: Long,
    noteStyle: NoteStyle,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val isTransparentBg = ColorPickerUtils.isTransparent(pageBackgroundColor)
    val bgColor = if (isTransparentBg) AppColors.Background else Color(pageBackgroundColor)
    val dotGridColor = AppColors.TextSecondary.copy(alpha = 0.14f)
    val cardColor = Color(noteColor)
    val inkColor = Color(textColor)
    val outerPad = if (compact) 5.dp else 8.dp
    val outerTopPad = when (noteStyle) {
        NoteStyle.TAPED, NoteStyle.PINNED -> if (compact) 8.dp else 12.dp
        else -> outerPad
    }
    val innerPad = if (compact) 6.dp else 10.dp

    Box(
        modifier = modifier
            .background(bgColor)
            .drawBehind {
                if (isTransparentBg) {
                    val step = if (compact) 8.dp.toPx() else 12.dp.toPx()
                    var y = step / 2f
                    while (y < size.height) {
                        var x = step / 2f
                        while (x < size.width) {
                            drawCircle(
                                color = dotGridColor,
                                radius = 1.dp.toPx(),
                                center = Offset(x, y)
                            )
                            x += step
                        }
                        y += step
                    }
                }
            }
            .padding(
                start = outerPad,
                end = outerPad,
                top = outerTopPad,
                bottom = outerPad
            )
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val minDim = minOf(maxWidth, maxHeight)
            val foldDp = (minDim * 0.22f).coerceIn(
                if (compact) 8.dp else 18.dp,
                if (compact) 14.dp else 32.dp
            )
            val innerTopPad = when (noteStyle) {
                NoteStyle.FOLDED -> foldDp + if (compact) 4.dp else 8.dp
                NoteStyle.TAPED -> if (compact) 9.dp else 14.dp
                NoteStyle.PINNED -> if (compact) 11.dp else 16.dp
                NoteStyle.LINED -> if (compact) 10.dp else 16.dp
                else -> innerPad
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val w = size.width
                        val h = size.height
                        when (noteStyle) {
                            NoteStyle.CLASSIC -> {
                                val r = if (compact) 7.dp.toPx() else 12.dp.toPx()
                                drawRoundRect(
                                    color = cardColor,
                                    cornerRadius = CornerRadius(r, r)
                                )
                                drawRoundRect(
                                    color = inkColor.copy(alpha = 0.14f),
                                    cornerRadius = CornerRadius(r, r),
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }
                            NoteStyle.ROUNDED -> {
                                val r = if (compact) 14.dp.toPx() else 22.dp.toPx()
                                drawRoundRect(
                                    color = cardColor,
                                    cornerRadius = CornerRadius(r, r)
                                )
                            }
                            NoteStyle.FOLDED -> {
                                val fold = foldDp.toPx()
                                val notePath = Path().apply {
                                    moveTo(fold, 0f)
                                    lineTo(w, 0f)
                                    lineTo(w, h)
                                    lineTo(0f, h)
                                    lineTo(0f, fold)
                                    close()
                                }
                                drawPath(notePath, color = cardColor)

                                val foldShadow = Path().apply {
                                    moveTo(0f, 0f)
                                    lineTo(fold, 0f)
                                    lineTo(0f, fold)
                                    close()
                                }
                                drawPath(foldShadow, color = Color.Black.copy(alpha = 0.25f))

                                val foldFlapColor = Color(
                                    red = (cardColor.red + (1f - cardColor.red) * 0.18f).coerceIn(0f, 1f),
                                    green = (cardColor.green + (1f - cardColor.green) * 0.18f).coerceIn(0f, 1f),
                                    blue = (cardColor.blue + (1f - cardColor.blue) * 0.18f).coerceIn(0f, 1f),
                                    alpha = 1f
                                )
                                val foldPath = Path().apply {
                                    moveTo(fold, 0f)
                                    lineTo(0f, fold)
                                    lineTo(fold, fold)
                                    close()
                                }
                                drawPath(foldPath, color = foldFlapColor)
                            }
                            NoteStyle.TAPED -> {
                                val r = 3.dp.toPx()
                                drawRoundRect(
                                    color = cardColor,
                                    cornerRadius = CornerRadius(r, r)
                                )
                                val tapeW = w * 0.36f
                                val tapeH = if (compact) 7.dp.toPx() else 11.dp.toPx()
                                val tapeLeft = (w - tapeW) / 2f
                                val tapeTop = -tapeH / 2f
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.4f),
                                    topLeft = Offset(tapeLeft, tapeTop),
                                    size = Size(tapeW, tapeH),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }
                            NoteStyle.PINNED -> {
                                val r = 4.dp.toPx()
                                drawRoundRect(
                                    color = cardColor,
                                    cornerRadius = CornerRadius(r, r)
                                )
                                val pinR = if (compact) 4.dp.toPx() else 5.5.dp.toPx()
                                val pinCenter = Offset(w / 2f, if (compact) 1.dp.toPx() else 2.dp.toPx())
                                drawCircle(
                                    color = Color.Black.copy(alpha = 0.35f),
                                    radius = pinR,
                                    center = Offset(pinCenter.x + 1.dp.toPx(), pinCenter.y + 1.5.dp.toPx())
                                )
                                drawCircle(
                                    color = Color(0xFFE56B6B),
                                    radius = pinR,
                                    center = pinCenter
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.65f),
                                    radius = pinR * 0.3f,
                                    center = Offset(pinCenter.x - pinR * 0.28f, pinCenter.y - pinR * 0.28f)
                                )
                            }
                            NoteStyle.HEADER_CARD -> {
                                val r = if (compact) 7.dp.toPx() else 12.dp.toPx()
                                drawRoundRect(
                                    color = cardColor,
                                    cornerRadius = CornerRadius(r, r)
                                )
                                val clip = Path().apply {
                                    addRoundRect(RoundRect(Rect(0f, 0f, w, h), CornerRadius(r, r)))
                                }
                                clipPath(clip) {
                                    val bandH = if (compact) 14.dp.toPx() else 26.dp.toPx()
                                    drawRect(
                                        color = shiftPreviewTone(cardColor),
                                        size = Size(w, bandH)
                                    )
                                    drawLine(
                                        color = inkColor.copy(alpha = 0.16f),
                                        start = Offset(0f, bandH),
                                        end = Offset(w, bandH),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }
                            }
                            NoteStyle.LINED -> {
                                val r = if (compact) 6.dp.toPx() else 9.dp.toPx()
                                drawRoundRect(
                                    color = cardColor,
                                    cornerRadius = CornerRadius(r, r)
                                )
                                val clip = Path().apply {
                                    addRoundRect(RoundRect(Rect(0f, 0f, w, h), CornerRadius(r, r)))
                                }
                                clipPath(clip) {
                                    val bandH = if (compact) 7.dp.toPx() else 11.dp.toPx()
                                    drawRect(color = shiftPreviewTone(cardColor), size = Size(w, bandH))

                                    val dotCount = 5
                                    val dotStep = w / (dotCount + 1)
                                    for (i in 1..dotCount) {
                                        drawCircle(
                                            color = inkColor.copy(alpha = 0.35f),
                                            radius = if (compact) 1.dp.toPx() else 1.5.dp.toPx(),
                                            center = Offset(dotStep * i, bandH / 2f)
                                        )
                                    }

                                    val step = if (compact) 9.dp.toPx() else 14.dp.toPx()
                                    var y = bandH + step
                                    while (y < h - 4.dp.toPx()) {
                                        drawLine(
                                            color = inkColor.copy(alpha = 0.16f),
                                            start = Offset(6.dp.toPx(), y),
                                            end = Offset(w - 6.dp.toPx(), y),
                                            strokeWidth = 1.dp.toPx()
                                        )
                                        y += step
                                    }
                                }
                            }
                            NoteStyle.OUTLINED -> {
                                val r = if (compact) 7.dp.toPx() else 11.dp.toPx()
                                drawRoundRect(
                                    color = cardColor,
                                    cornerRadius = CornerRadius(r, r)
                                )
                                drawRoundRect(
                                    color = inkColor.copy(alpha = 0.78f),
                                    cornerRadius = CornerRadius(r, r),
                                    style = Stroke(width = if (compact) 1.5.dp.toPx() else 2.dp.toPx())
                                )
                            }
                            NoteStyle.SQUARE -> {
                                val r = 2.dp.toPx()
                                drawRoundRect(
                                    color = cardColor,
                                    cornerRadius = CornerRadius(r, r)
                                )
                            }
                        }
                    }
                    .padding(
                        start = innerPad,
                        end = innerPad,
                        top = innerTopPad,
                        bottom = innerPad
                    ),
                content = content
            )
        }
    }
}

private fun shiftPreviewTone(cardColor: Color): Color = if (cardColor.luminance() > 0.45f) {
    cardColor.copy(
        red = cardColor.red * 0.86f,
        green = cardColor.green * 0.86f,
        blue = cardColor.blue * 0.86f
    )
} else {
    Color(
        red = (cardColor.red + (1f - cardColor.red) * 0.16f).coerceIn(0f, 1f),
        green = (cardColor.green + (1f - cardColor.green) * 0.16f).coerceIn(0f, 1f),
        blue = (cardColor.blue + (1f - cardColor.blue) * 0.16f).coerceIn(0f, 1f),
        alpha = 1f
    )
}

@Composable
fun NoteStyleSelector(
    selectedStyle: NoteStyle,
    pageBackgroundColor: Long,
    noteColor: Long,
    textColor: Long,
    onSelectStyle: (NoteStyle) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(NoteStyle.entries) { style ->
            val isSelected = style == selectedStyle
            Column(
                modifier = Modifier
                    .width(106.dp)
                    .clip(ZtickyTokens.TileShape)
                    .background(AppColors.CardBackground)
                    .border(
                        width = if (isSelected) ZtickyTokens.SelectedBorderWidth else ZtickyTokens.HairlineWidth,
                        color = if (isSelected) AppColors.Accent else AppColors.SubtleBorder,
                        shape = ZtickyTokens.TileShape
                    )
                    .clickable { onSelectStyle(style) }
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    NoteStylePreviewBox(
                        pageBackgroundColor = pageBackgroundColor,
                        noteColor = noteColor,
                        textColor = textColor,
                        noteStyle = style,
                        compact = true,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(textColor).copy(alpha = 0.85f))
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(textColor).copy(alpha = 0.55f))
                        )
                    }
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(AppColors.Accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = AppColors.OnAccent,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = noteStyleLabel(style),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected) AppColors.TextPrimary else AppColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private enum class ColorTarget {
    BACKGROUND,
    NOTE,
    TEXT
}

@Composable
fun ColorCustomizationPanel(
    pageBackgroundColor: Long,
    noteColor: Long,
    textColor: Long,
    allowTransparentBackground: Boolean = false,
    onPageBackgroundChange: (Long) -> Unit,
    onNoteColorChange: (Long) -> Unit,
    onTextColorChange: (Long) -> Unit
) {
    var activeTarget by remember { mutableStateOf<ColorTarget?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ColorPickerRow(
            label = stringResource(R.string.color_background),
            colorValue = pageBackgroundColor,
            onClick = { activeTarget = ColorTarget.BACKGROUND }
        )
        ColorPickerRow(
            label = stringResource(R.string.color_note),
            colorValue = noteColor,
            onClick = { activeTarget = ColorTarget.NOTE }
        )
        ColorPickerRow(
            label = stringResource(R.string.color_text),
            colorValue = textColor,
            onClick = { activeTarget = ColorTarget.TEXT }
        )
    }

    activeTarget?.let { target ->
        val (dialogTitle, initialColor) = when (target) {
            ColorTarget.BACKGROUND -> stringResource(R.string.color_background) to pageBackgroundColor
            ColorTarget.NOTE -> stringResource(R.string.color_note) to noteColor
            ColorTarget.TEXT -> stringResource(R.string.color_text) to textColor
        }
        ColorPickerDialog(
            title = dialogTitle,
            initialColor = initialColor,
            allowTransparent = allowTransparentBackground && target == ColorTarget.BACKGROUND,
            onDismiss = { activeTarget = null },
            onConfirm = { chosen ->
                when (target) {
                    ColorTarget.BACKGROUND -> onPageBackgroundChange(chosen)
                    ColorTarget.NOTE -> onNoteColorChange(chosen)
                    ColorTarget.TEXT -> onTextColorChange(chosen)
                }
                activeTarget = null
            }
        )
    }
}

@Composable
private fun ColorPickerRow(
    label: String,
    colorValue: Long,
    onClick: () -> Unit
) {
    val isTransparent = ColorPickerUtils.isTransparent(colorValue)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ZtickyTokens.CardShape)
            .background(AppColors.CardBackground)
            .border(ZtickyTokens.HairlineWidth, AppColors.SubtleBorder, ZtickyTokens.CardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isTransparent) {
            Canvas(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(AppColors.Background)
                    .border(ZtickyTokens.HairlineWidth, AppColors.BorderStrong, CircleShape)
            ) {
                drawLine(
                    color = AppColors.Danger.copy(alpha = 0.8f),
                    start = Offset(6.dp.toPx(), size.height - 6.dp.toPx()),
                    end = Offset(size.width - 6.dp.toPx(), 6.dp.toPx()),
                    strokeWidth = 2.dp.toPx()
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(colorValue))
                    .border(ZtickyTokens.HairlineWidth, AppColors.BorderStrong, CircleShape)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = AppColors.TextPrimary
            )
            Text(
                text = if (isTransparent) {
                    stringResource(R.string.color_transparent)
                } else {
                    ColorPickerUtils.formatHex(colorValue)
                },
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.TextSecondary
            )
        }
        Icon(
            imageVector = Icons.Outlined.Palette,
            contentDescription = null,
            tint = AppColors.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}
