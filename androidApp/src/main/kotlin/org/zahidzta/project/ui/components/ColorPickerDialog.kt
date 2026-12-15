package org.zahidzta.project.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.zahidzta.project.R
import org.zahidzta.project.ui.theme.AppColors
import org.zahidzta.project.ui.theme.ZtickyTokens
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

object ColorPickerUtils {

    fun isTransparent(argb: Long): Boolean = ((argb ushr 24) and 0xFFL) == 0L

    fun formatHex(argb: Long): String {
        val rgb = argb and 0xFFFFFFL
        return String.format(Locale.US, "#%06X", rgb)
    }

    fun parseHex(input: String): Long? {
        val clean = input.trim().removePrefix("#")
        if (clean.length != 6) return null
        val rgb = clean.toLongOrNull(16) ?: return null
        return 0xFF000000L or rgb
    }

    fun hsvToArgb(hue: Float, saturation: Float, value: Float): Long {
        val h = ((hue % 360f) + 360f) % 360f
        val s = saturation.coerceIn(0f, 1f)
        val v = value.coerceIn(0f, 1f)

        val c = v * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = v - c

        val (r1, g1, b1) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }

        val r = ((r1 + m) * 255f).roundToInt().coerceIn(0, 255)
        val g = ((g1 + m) * 255f).roundToInt().coerceIn(0, 255)
        val b = ((b1 + m) * 255f).roundToInt().coerceIn(0, 255)

        return 0xFF000000L or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
    }

    fun argbToHsv(argb: Long): FloatArray {
        val r = ((argb shr 16) and 0xFF) / 255f
        val g = ((argb shr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f

        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val delta = max - min

        val hue = when {
            delta == 0f -> 0f
            max == r -> 60f * (((g - b) / delta) % 6f)
            max == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }

        val saturation = if (max == 0f) 0f else delta / max
        val value = max

        return floatArrayOf(hue, saturation, value)
    }
}

private val quickPresetColors = listOf(
    0xFF0B0B0FL,
    0xFF1C1C22L,
    0xFF1A1A2EL,
    0xFF16213EL,
    0xFF0F3460L,
    0xFF533483L,
    0xFF2F6FEEL,
    0xFFFFF59DL,
    0xFFFFE082L,
    0xFFFFCCBCL,
    0xFFF8BBD0L,
    0xFFC8E6C9L,
    0xFFB3E5FCL,
    0xFFD1C4E9L,
    0xFFFFFFFFL,
    0xFFF2F2F5L,
    0xFF1A1A1AL
)

private val hueRainbowColors = listOf(
    Color(0xFFFF0000),
    Color(0xFFFFFF00),
    Color(0xFF00FF00),
    Color(0xFF00FFFF),
    Color(0xFF0000FF),
    Color(0xFFFF00FF),
    Color(0xFFFF0000)
)

@Composable
fun ColorPickerDialog(
    title: String,
    initialColor: Long,
    allowTransparent: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val seedColor = if (ColorPickerUtils.isTransparent(initialColor)) 0xFF0B0B0FL else initialColor
    val initialHsv = remember(seedColor) { ColorPickerUtils.argbToHsv(seedColor) }
    var hue by remember(seedColor) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(seedColor) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(seedColor) { mutableFloatStateOf(initialHsv[2]) }
    var hexText by remember(seedColor) { mutableStateOf(ColorPickerUtils.formatHex(seedColor)) }

    val selectedArgb = ColorPickerUtils.hsvToArgb(hue, saturation, value)
    val currentHue by rememberUpdatedState(hue)
    val currentSat by rememberUpdatedState(saturation)
    val currentVal by rememberUpdatedState(value)

    fun updateFromSv(offset: Offset, width: Float, height: Float) {
        if (width <= 0f || height <= 0f) return
        val newSat = (offset.x / width).coerceIn(0f, 1f)
        val newVal = (1f - (offset.y / height)).coerceIn(0f, 1f)
        saturation = newSat
        value = newVal
        hexText = ColorPickerUtils.formatHex(ColorPickerUtils.hsvToArgb(currentHue, newSat, newVal))
    }

    fun updateHue(offsetX: Float, width: Float) {
        if (width <= 0f) return
        val newHue = ((offsetX / width).coerceIn(0f, 1f)) * 360f
        hue = newHue
        hexText = ColorPickerUtils.formatHex(ColorPickerUtils.hsvToArgb(newHue, currentSat, currentVal))
    }

    TechnicalDialog(
        onDismissRequest = onDismiss,
        title = title,
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.color_picker_cancel),
                    style = MaterialTheme.typography.labelLarge,
                    color = AppColors.TextSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedArgb) },
                shape = ZtickyTokens.ButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.Accent,
                    contentColor = AppColors.OnAccent
                )
            ) {
                Text(
                    text = stringResource(R.string.color_picker_apply),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 2D Saturation / Value panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(ZtickyTokens.HairlineWidth, AppColors.SubtleBorder, RoundedCornerShape(12.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                updateFromSv(offset, size.width.toFloat(), size.height.toFloat())
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                updateFromSv(change.position, size.width.toFloat(), size.height.toFloat())
                            }
                        }
                ) {
                    val pureHue = Color(ColorPickerUtils.hsvToArgb(hue, 1f, 1f))
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.White, pureHue)
                        )
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black)
                        )
                    )
                    val cx = saturation * size.width
                    val cy = (1f - value) * size.height
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.55f),
                        radius = 10.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 9.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }

            // Hue rainbow bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(ZtickyTokens.PillShape)
                    .border(ZtickyTokens.HairlineWidth, AppColors.SubtleBorder, ZtickyTokens.PillShape)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                updateHue(offset.x, size.width.toFloat())
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                updateHue(change.position.x, size.width.toFloat())
                            }
                        }
                ) {
                    drawRect(brush = Brush.horizontalGradient(colors = hueRainbowColors))
                    val tx = ((hue / 360f).coerceIn(0f, 1f)) * size.width
                    val cy = size.height / 2f
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.45f),
                        radius = 10.dp.toPx(),
                        center = Offset(tx, cy),
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 9.dp.toPx(),
                        center = Offset(tx, cy),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
            }

            // Selected swatch + Hex input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(selectedArgb))
                        .border(ZtickyTokens.HairlineWidth, AppColors.BorderStrong, RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.width(12.dp))
                OutlinedTextField(
                    value = hexText,
                    onValueChange = { raw ->
                        hexText = raw.take(7)
                        ColorPickerUtils.parseHex(raw)?.let { parsed ->
                            val hsv = ColorPickerUtils.argbToHsv(parsed)
                            hue = hsv[0]
                            saturation = hsv[1]
                            value = hsv[2]
                        }
                    },
                    label = { Text(stringResource(R.string.color_picker_hex_label)) },
                    singleLine = true,
                    shape = ZtickyTokens.FieldShape,
                    colors = TechnicalTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }

            // Quick preset swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.color_picker_presets),
                        style = MaterialTheme.typography.labelMedium,
                        color = AppColors.TextSecondary
                    )
                    if (allowTransparent) {
                        val isCurrentlyTransparent = ColorPickerUtils.isTransparent(initialColor)
                        Box(
                            modifier = Modifier
                                .clip(ZtickyTokens.PillShape)
                                .background(if (isCurrentlyTransparent) AppColors.AccentSurface else AppColors.CardBackgroundAlt)
                                .border(
                                    width = if (isCurrentlyTransparent) 1.5.dp else ZtickyTokens.HairlineWidth,
                                    color = if (isCurrentlyTransparent) AppColors.Accent else AppColors.SubtleBorder,
                                    shape = ZtickyTokens.PillShape
                                )
                                .clickable { onConfirm(0x00000000L) }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.color_transparent),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCurrentlyTransparent) AppColors.Accent else AppColors.TextPrimary
                            )
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickPresetColors) { preset ->
                        val isMatch = (preset and 0xFFFFFFL) == (selectedArgb and 0xFFFFFFL)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(preset))
                                .border(
                                    width = if (isMatch) 2.dp else 1.dp,
                                    color = if (isMatch) AppColors.Accent else AppColors.BorderStrong,
                                    shape = CircleShape
                                )
                                .clickable {
                                    val hsv = ColorPickerUtils.argbToHsv(preset)
                                    hue = hsv[0]
                                    saturation = hsv[1]
                                    value = hsv[2]
                                    hexText = ColorPickerUtils.formatHex(preset)
                                }
                        )
                    }
                }
            }
        }
    }
}
