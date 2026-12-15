package org.zahidzta.project.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import org.zahidzta.project.data.local.entity.NoteStyle
import kotlin.math.pow
import kotlin.math.roundToInt

data class WidgetLayoutMetrics(
    val bmpWidth: Int,
    val bmpHeight: Int,
    val pxPerDp: Float,
    val insetSideDp: Float,
    val insetTopDp: Float,
    val foldDp: Float,
    val rotationDropDp: Float,
    val headerBandDp: Float,
    val contentStartDp: Float,
    val contentEndDp: Float,
    val contentTopDp: Float,
    val contentBottomDp: Float
)

object WidgetShapeBitmapRenderer {

    fun computeMetrics(
        widthDp: Float,
        heightDp: Float,
        noteStyle: NoteStyle,
        isTransparentBg: Boolean,
        textSizeSp: Float = 16f,
        maxSidePx: Int = 380
    ): WidgetLayoutMetrics {
        val safeW = widthDp.coerceAtLeast(64f)
        val safeH = heightDp.coerceAtLeast(64f)
        val scale = maxSidePx / maxOf(safeW, safeH)
        val bmpWidth = (safeW * scale).roundToInt().coerceIn(64, maxSidePx)
        val bmpHeight = (safeH * scale).roundToInt().coerceIn(64, maxSidePx)

        val insetSideDp = when (noteStyle) {
            NoteStyle.CLASSIC -> if (isTransparentBg) 2f else 8f
            NoteStyle.ROUNDED, NoteStyle.HEADER_CARD -> if (isTransparentBg) 4f else 10f
            NoteStyle.OUTLINED -> 6f
            NoteStyle.LINED -> 8f
            NoteStyle.SQUARE -> 8f
            NoteStyle.FOLDED, NoteStyle.TAPED, NoteStyle.PINNED -> 10f
        }
        val insetTopDp = when (noteStyle) {
            NoteStyle.TAPED -> 14f
            NoteStyle.PINNED -> 16f
            else -> insetSideDp
        }

        val noteWidthDp = (safeW - insetSideDp * 2f).coerceAtLeast(40f)
        val noteHeightDp = (safeH - insetTopDp - insetSideDp).coerceAtLeast(40f)
        val minNoteDimDp = minOf(noteWidthDp, noteHeightDp)

        val foldDp = if (noteStyle == NoteStyle.FOLDED) {
            (minNoteDimDp * 0.16f).coerceIn(20f, 40f)
        } else {
            0f
        }
        val rotationDropDp = if (noteStyle == NoteStyle.FOLDED) {
            (noteWidthDp / 2f) * 0.045f
        } else {
            0f
        }
        val headerBandDp = (textSizeSp + 30f).coerceIn(42f, 68f)

        val contentStartDp: Float
        val contentEndDp: Float
        val contentTopDp: Float
        val contentBottomDp: Float

        when (noteStyle) {
            NoteStyle.FOLDED -> {
                contentStartDp = insetSideDp + 14f
                contentEndDp = insetSideDp + 14f
                contentTopDp = insetTopDp + foldDp + rotationDropDp + 8f
                contentBottomDp = insetSideDp + rotationDropDp + 12f
            }
            NoteStyle.TAPED -> {
                contentStartDp = insetSideDp + 12f
                contentEndDp = insetSideDp + 12f
                contentTopDp = insetTopDp + 14f
                contentBottomDp = insetSideDp + 12f
            }
            NoteStyle.PINNED -> {
                contentStartDp = insetSideDp + 12f
                contentEndDp = insetSideDp + 12f
                contentTopDp = insetTopDp + 16f
                contentBottomDp = insetSideDp + 12f
            }
            NoteStyle.LINED -> {
                contentStartDp = insetSideDp + 12f
                contentEndDp = insetSideDp + 12f
                contentTopDp = insetTopDp + 20f
                contentBottomDp = insetSideDp + 12f
            }
            NoteStyle.ROUNDED -> {
                contentStartDp = insetSideDp + 16f
                contentEndDp = insetSideDp + 16f
                contentTopDp = insetTopDp + 16f
                contentBottomDp = insetSideDp + 16f
            }
            NoteStyle.HEADER_CARD -> {
                contentStartDp = insetSideDp + 14f
                contentEndDp = insetSideDp + 14f
                contentTopDp = insetTopDp + 12f
                contentBottomDp = insetSideDp + 12f
            }
            NoteStyle.CLASSIC, NoteStyle.OUTLINED, NoteStyle.SQUARE -> {
                contentStartDp = insetSideDp + 14f
                contentEndDp = insetSideDp + 14f
                contentTopDp = insetTopDp + 14f
                contentBottomDp = insetSideDp + 14f
            }
        }

        return WidgetLayoutMetrics(
            bmpWidth = bmpWidth,
            bmpHeight = bmpHeight,
            pxPerDp = scale,
            insetSideDp = insetSideDp,
            insetTopDp = insetTopDp,
            foldDp = foldDp,
            rotationDropDp = rotationDropDp,
            headerBandDp = headerBandDp,
            contentStartDp = contentStartDp,
            contentEndDp = contentEndDp,
            contentTopDp = contentTopDp,
            contentBottomDp = contentBottomDp
        )
    }

    fun render(
        pageBackgroundColor: Long,
        noteColor: Long,
        textColor: Long,
        noteStyle: NoteStyle,
        widthDp: Float = 200f,
        heightDp: Float = 200f,
        textSizeSp: Float = 16f
    ): Bitmap {
        val isTransparentBg = ((pageBackgroundColor ushr 24) and 0xFFL) == 0L
        val metrics = computeMetrics(
            widthDp = widthDp,
            heightDp = heightDp,
            noteStyle = noteStyle,
            isTransparentBg = isTransparentBg,
            textSizeSp = textSizeSp
        )
        val px = metrics.pxPerDp
        val bitmap = Bitmap.createBitmap(metrics.bmpWidth, metrics.bmpHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        if (isTransparentBg) {
            canvas.drawColor(Color.TRANSPARENT)
        } else {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pageBackgroundColor.toInt()
            }
            val bgRadius = 16f * px
            canvas.drawRoundRect(
                RectF(0f, 0f, metrics.bmpWidth.toFloat(), metrics.bmpHeight.toFloat()),
                bgRadius,
                bgRadius,
                bgPaint
            )
        }

        val left = metrics.insetSideDp * px
        val top = metrics.insetTopDp * px
        val right = metrics.bmpWidth - metrics.insetSideDp * px
        val bottom = metrics.bmpHeight - metrics.insetSideDp * px
        val width = (right - left).coerceAtLeast(1f)
        val rect = RectF(left, top, right, bottom)
        val centerX = metrics.bmpWidth / 2f
        val centerY = metrics.bmpHeight / 2f

        val resolvedNoteColor = noteColor.toInt()
        val resolvedTextColor = textColor.toInt()
        val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = resolvedNoteColor }
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(65, 0, 0, 0) }

        when (noteStyle) {
            NoteStyle.CLASSIC -> {
                val radius = 16f * px
                canvas.drawRoundRect(rect, radius, radius, notePaint)
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1f * px
                    color = withAlpha(resolvedTextColor, 28)
                }
                canvas.drawRoundRect(rect, radius, radius, borderPaint)
            }
            NoteStyle.ROUNDED -> {
                val radius = 34f * px
                canvas.drawRoundRect(
                    RectF(left + 2.5f * px, top + 3.5f * px, right + 2.5f * px, bottom + 3.5f * px),
                    radius,
                    radius,
                    shadowPaint
                )
                canvas.drawRoundRect(rect, radius, radius, notePaint)
            }
            NoteStyle.FOLDED -> {
                canvas.save()
                canvas.rotate(-2.5f, centerX, centerY)
                val fold = metrics.foldDp * px
                val shadowOffset = 4f * px
                val shadowPath = Path().apply {
                    moveTo(left + fold + shadowOffset, top + shadowOffset)
                    lineTo(right + shadowOffset, top + shadowOffset)
                    lineTo(right + shadowOffset, bottom + shadowOffset)
                    lineTo(left + shadowOffset, bottom + shadowOffset)
                    lineTo(left + shadowOffset, top + fold + shadowOffset)
                    close()
                }
                canvas.drawPath(shadowPath, shadowPaint)

                val foldShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(65, 0, 0, 0) }
                val foldShadowPath = Path().apply {
                    moveTo(left, top)
                    lineTo(left + fold, top)
                    lineTo(left, top + fold)
                    close()
                }
                canvas.drawPath(foldShadowPath, foldShadowPaint)

                val notePath = Path().apply {
                    moveTo(left + fold, top)
                    lineTo(right, top)
                    lineTo(right, bottom)
                    lineTo(left, bottom)
                    lineTo(left, top + fold)
                    close()
                }
                canvas.drawPath(notePath, notePaint)

                val foldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = lightenColor(resolvedNoteColor, 0.16f)
                }
                val foldPath = Path().apply {
                    moveTo(left + fold, top)
                    lineTo(left, top + fold)
                    lineTo(left + fold, top + fold)
                    close()
                }
                canvas.drawPath(foldPath, foldPaint)
                canvas.restore()
            }
            NoteStyle.TAPED -> {
                canvas.save()
                canvas.rotate(-1.5f, centerX, centerY)
                val radius = 4f * px
                canvas.drawRoundRect(
                    RectF(left + 3f * px, top + 3.5f * px, right + 3f * px, bottom + 3.5f * px),
                    radius,
                    radius,
                    shadowPaint
                )
                canvas.drawRoundRect(rect, radius, radius, notePaint)

                val tapeWidth = (width * 0.34f).coerceIn(48f * px, 110f * px)
                val tapeHeight = 16f * px
                val tapeLeft = left + (width - tapeWidth) / 2f
                val tapeTop = top - tapeHeight / 2f
                val tapeRect = RectF(tapeLeft, tapeTop, tapeLeft + tapeWidth, tapeTop + tapeHeight)
                val tapePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(115, 255, 255, 255) }
                val tapeBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1f * px
                    color = Color.argb(80, 255, 255, 255)
                }
                canvas.drawRoundRect(tapeRect, 3f * px, 3f * px, tapePaint)
                canvas.drawRoundRect(tapeRect, 3f * px, 3f * px, tapeBorder)
                canvas.restore()
            }
            NoteStyle.PINNED -> {
                canvas.save()
                canvas.rotate(1.2f, centerX, centerY)
                val radius = 5f * px
                canvas.drawRoundRect(
                    RectF(left + 3f * px, top + 4f * px, right + 3f * px, bottom + 4f * px),
                    radius,
                    radius,
                    shadowPaint
                )
                canvas.drawRoundRect(rect, radius, radius, notePaint)

                val pinCenterX = left + width / 2f
                val pinCenterY = top + 4f * px
                val pinRadius = 8f * px
                val pinShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(95, 0, 0, 0) }
                canvas.drawCircle(pinCenterX + 1.5f * px, pinCenterY + 2.5f * px, pinRadius, pinShadow)
                val pinHeadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E56B6B") }
                canvas.drawCircle(pinCenterX, pinCenterY, pinRadius, pinHeadPaint)
                val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(170, 255, 255, 255) }
                canvas.drawCircle(pinCenterX - 2.3f * px, pinCenterY - 2.3f * px, 2.3f * px, highlightPaint)
                canvas.restore()
            }
            NoteStyle.HEADER_CARD -> {
                val radius = 18f * px
                canvas.drawRoundRect(rect, radius, radius, notePaint)
                canvas.save()
                val clipPath = Path().apply {
                    addRoundRect(rect, radius, radius, Path.Direction.CW)
                }
                canvas.clipPath(clipPath)
                val headerBottom = top + metrics.headerBandDp * px
                val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = shiftToneForHeader(resolvedNoteColor)
                }
                canvas.drawRect(left, top, right, headerBottom, bandPaint)
                val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(resolvedTextColor, 36)
                    strokeWidth = 1f * px
                }
                canvas.drawLine(left, headerBottom, right, headerBottom, dividerPaint)
                canvas.restore()
            }
            NoteStyle.LINED -> {
                val radius = 12f * px
                canvas.drawRoundRect(
                    RectF(left + 2.5f * px, top + 3.5f * px, right + 2.5f * px, bottom + 3.5f * px),
                    radius,
                    radius,
                    shadowPaint
                )
                canvas.drawRoundRect(rect, radius, radius, notePaint)

                canvas.save()
                val clipPath = Path().apply {
                    addRoundRect(rect, radius, radius, Path.Direction.CW)
                }
                canvas.clipPath(clipPath)

                val bandHeight = 16f * px
                val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = shiftToneForHeader(resolvedNoteColor)
                }
                canvas.drawRect(left, top, right, top + bandHeight, bandPaint)

                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(resolvedTextColor, 95)
                }
                val dotCount = (width / (36f * px)).roundToInt().coerceIn(4, 9)
                val stepX = width / (dotCount + 1)
                for (i in 1..dotCount) {
                    canvas.drawCircle(left + stepX * i, top + bandHeight / 2f, 2.2f * px, dotPaint)
                }

                val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(resolvedTextColor, 42)
                    strokeWidth = 1f * px
                }
                val lineStep = 24f * px
                var lineY = top + 38f * px
                while (lineY < bottom - 10f * px) {
                    canvas.drawLine(left + 10f * px, lineY, right - 10f * px, lineY, linePaint)
                    lineY += lineStep
                }
                canvas.restore()
            }
            NoteStyle.OUTLINED -> {
                val radius = 16f * px
                canvas.drawRoundRect(rect, radius, radius, notePaint)
                val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 3f * px
                    color = withAlpha(resolvedTextColor, 200)
                }
                canvas.drawRoundRect(rect, radius, radius, strokePaint)
            }
            NoteStyle.SQUARE -> {
                val radius = 2f * px
                val hardShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(85, 0, 0, 0) }
                canvas.drawRoundRect(
                    RectF(left + 4.5f * px, top + 4.5f * px, right + 4.5f * px, bottom + 4.5f * px),
                    radius,
                    radius,
                    hardShadow
                )
                canvas.drawRoundRect(rect, radius, radius, notePaint)
            }
        }

        return bitmap
    }

    private fun shiftToneForHeader(color: Int): Int {
        val r = Color.red(color) / 255.0
        val g = Color.green(color) / 255.0
        val b = Color.blue(color) / 255.0
        fun channel(c: Double) = if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        val luminance = 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)
        return if (luminance > 0.45) darkenColor(color, 0.14f) else lightenColor(color, 0.14f)
    }

    private fun lightenColor(color: Int, factor: Float): Int {
        val r = (Color.red(color) + (255 - Color.red(color)) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) + (255 - Color.green(color)) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) + (255 - Color.blue(color)) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun darkenColor(color: Int, factor: Float): Int {
        val r = (Color.red(color) * (1f - factor)).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * (1f - factor)).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * (1f - factor)).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
