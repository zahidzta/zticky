package org.zahidzta.project.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import org.zahidzta.project.R
import org.zahidzta.project.data.local.entity.NoteStyle
import org.zahidzta.project.data.local.entity.StickyNotePosition
import org.zahidzta.project.ui.settings.LanguageManager
import kotlin.math.pow

object WallpaperGenerator {

    private fun resolveTypeface(fontFamily: String): Typeface = when (fontFamily) {
        "Serif" -> Typeface.SERIF
        "Monospace" -> Typeface.MONOSPACE
        "Cursive" -> Typeface.create("cursive", Typeface.NORMAL)
        else -> Typeface.SANS_SERIF
    }

    fun generate(
        context: Context,
        title: String,
        tasks: List<String>,
        fontFamily: String,
        textSizeSp: Float,
        stickyNotePosition: StickyNotePosition,
        width: Int,
        height: Int,
        pageBackgroundColor: Long = 0xFF0B0B0FL,
        noteColor: Long = 0xFF1A1A2EL,
        textColor: Long = 0xFFF2F2F5L,
        noteStyle: NoteStyle = NoteStyle.FOLDED
    ): Bitmap {
        val safeWidth = width.coerceAtLeast(1)
        val safeHeight = height.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(safeWidth, safeHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val density = context.resources.displayMetrics.density

        canvas.drawColor(pageBackgroundColor.toInt())

        val outerMargin = (48 * density).coerceAtMost(minOf(safeWidth, safeHeight) * 0.15f)
        val maxNoteWidth = (safeWidth - outerMargin * 2).coerceAtLeast(1f)
        val maxNoteHeight = (safeHeight - outerMargin * 2).coerceAtLeast(1f)

        var noteWidth = (safeWidth * 0.55f).coerceAtMost(maxNoteWidth)
        var noteHeight = noteWidth * 1.15f
        if (noteHeight > maxNoteHeight) {
            noteHeight = maxNoteHeight
            noteWidth = (noteHeight / 1.15f).coerceAtMost(maxNoteWidth)
        }

        val availableWidth = (safeWidth - noteWidth - (outerMargin * 2)).coerceAtLeast(0f)
        val availableHeight = (safeHeight - noteHeight - (outerMargin * 2)).coerceAtLeast(0f)

        val noteLeft = outerMargin + (availableWidth * stickyNotePosition.horizontalFraction)
        val noteTop = outerMargin + (availableHeight * stickyNotePosition.verticalFraction)

        val centerX = noteLeft + noteWidth / 2f
        val centerY = noteTop + noteHeight / 2f

        val resolvedNoteColor = noteColor.toInt()
        val resolvedTextColor = textColor.toInt()
        val cornerFold = noteWidth * 0.18f
        val rotationDegrees = when (noteStyle) {
            NoteStyle.FOLDED -> -6f
            NoteStyle.TAPED -> -2f
            NoteStyle.PINNED -> 1.5f
            else -> 0f
        }

        // Todo el dibujo del post-it (silueta + texto) se rota junto, como una unidad
        canvas.save()
        if (rotationDegrees != 0f) {
            canvas.rotate(rotationDegrees, centerX, centerY)
        }

        drawNoteByStyle(
            canvas = canvas,
            left = noteLeft,
            top = noteTop,
            width = noteWidth,
            height = noteHeight,
            noteColor = resolvedNoteColor,
            textColor = resolvedTextColor,
            noteStyle = noteStyle,
            cornerFold = cornerFold,
            textSizeSp = textSizeSp,
            density = density
        )

        val innerPadding = (24 * density).coerceAtMost(noteWidth * 0.15f)
        val contentWidth = (noteWidth - innerPadding * 2).toInt().coerceAtLeast(1)
        val noteBottomSafeZone = noteTop + noteHeight - innerPadding
        val topClipOffset = when (noteStyle) {
            NoteStyle.FOLDED -> cornerFold
            NoteStyle.TAPED -> innerPadding + (10 * density)
            NoteStyle.PINNED -> innerPadding + (14 * density)
            NoteStyle.LINED -> innerPadding + (14 * density)
            else -> innerPadding
        }

        canvas.save()
        canvas.clipRect(
            noteLeft + innerPadding,
            noteTop + topClipOffset,
            noteLeft + noteWidth - innerPadding,
            noteBottomSafeZone
        )

        var yOffset = when (noteStyle) {
            NoteStyle.FOLDED -> noteTop + cornerFold + (16 * density)
            NoteStyle.TAPED, NoteStyle.LINED -> noteTop + innerPadding + (14 * density)
            NoteStyle.PINNED -> noteTop + innerPadding + (18 * density)
            else -> noteTop + innerPadding
        }

        if (title.isNotBlank()) {
            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = resolvedTextColor
                typeface = Typeface.create(resolveTypeface(fontFamily), Typeface.BOLD)
                textSize = (textSizeSp + 6) * density
            }
            val titleLayout = StaticLayout.Builder
                .obtain(title, 0, title.length, titlePaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .build()

            canvas.save()
            canvas.translate(noteLeft + innerPadding, yOffset)
            titleLayout.draw(canvas)
            canvas.restore()

            yOffset += titleLayout.height + (if (noteStyle == NoteStyle.HEADER_CARD) 24 * density else 18 * density)
        }

        val taskPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(resolvedTextColor, 225)
            typeface = resolveTypeface(fontFamily)
            textSize = textSizeSp * density
        }

        val sampleMoreText = LanguageManager.getLocalizedString(
            context,
            R.string.wallpaper_more_items,
            tasks.size.coerceAtLeast(1)
        )
        val sampleMoreLayout = StaticLayout.Builder
            .obtain(sampleMoreText, 0, sampleMoreText.length, taskPaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()
        val moreReserve = sampleMoreLayout.height + (8 * density)

        for (index in tasks.indices) {
            val line = "•  ${tasks[index]}"
            val taskLayout = StaticLayout.Builder
                .obtain(line, 0, line.length, taskPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .build()

            val hasMoreAfterThis = index < tasks.lastIndex
            val requiredHeight = taskLayout.height + (if (hasMoreAfterThis) moreReserve else 0f)

            if (yOffset + requiredHeight > noteBottomSafeZone) {
                val remaining = tasks.size - index
                val moreText = LanguageManager.getLocalizedString(context, R.string.wallpaper_more_items, remaining)
                val moreLayout = StaticLayout.Builder
                    .obtain(moreText, 0, moreText.length, taskPaint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .build()
                if (yOffset + moreLayout.height <= noteBottomSafeZone) {
                    canvas.save()
                    canvas.translate(noteLeft + innerPadding, yOffset)
                    moreLayout.draw(canvas)
                    canvas.restore()
                }
                break
            }

            canvas.save()
            canvas.translate(noteLeft + innerPadding, yOffset)
            taskLayout.draw(canvas)
            canvas.restore()

            yOffset += taskLayout.height + (12 * density)
        }

        canvas.restore() // fin del clip de contenido
        canvas.restore() // fin de la rotación

        return bitmap
    }

    private fun drawNoteByStyle(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        noteColor: Int,
        textColor: Int,
        noteStyle: NoteStyle,
        cornerFold: Float,
        textSizeSp: Float,
        density: Float
    ) {
        val right = left + width
        val bottom = top + height
        val rect = RectF(left, top, right, bottom)
        val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = noteColor }
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(85, 0, 0, 0)
        }

        when (noteStyle) {
            NoteStyle.CLASSIC -> {
                val radius = 16 * density
                val shadowOffset = 8 * density
                canvas.drawRoundRect(
                    RectF(left + shadowOffset, top + shadowOffset, right + shadowOffset, bottom + shadowOffset),
                    radius,
                    radius,
                    shadowPaint
                )
                canvas.drawRoundRect(rect, radius, radius, notePaint)
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1f * density
                    color = withAlpha(textColor, 36)
                }
                canvas.drawRoundRect(rect, radius, radius, borderPaint)
            }
            NoteStyle.FOLDED -> {
                drawFoldedNoteShape(canvas, left, top, width, height, noteColor, cornerFold, density)
            }
            NoteStyle.ROUNDED -> {
                val radius = 36 * density
                val shadowOffset = 8 * density
                canvas.drawRoundRect(
                    RectF(left + shadowOffset, top + shadowOffset, right + shadowOffset, bottom + shadowOffset),
                    radius,
                    radius,
                    shadowPaint
                )
                canvas.drawRoundRect(rect, radius, radius, notePaint)
            }
            NoteStyle.SQUARE -> {
                val radius = 2 * density
                val shadowOffset = 8 * density
                canvas.drawRoundRect(
                    RectF(left + shadowOffset, top + shadowOffset, right + shadowOffset, bottom + shadowOffset),
                    radius,
                    radius,
                    shadowPaint
                )
                canvas.drawRoundRect(rect, radius, radius, notePaint)
            }
            NoteStyle.OUTLINED -> {
                val radius = 16 * density
                val shadowOffset = 6 * density
                canvas.drawRoundRect(
                    RectF(left + shadowOffset, top + shadowOffset, right + shadowOffset, bottom + shadowOffset),
                    radius,
                    radius,
                    shadowPaint
                )
                canvas.drawRoundRect(rect, radius, radius, notePaint)
                val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2.5f * density
                    color = withAlpha(textColor, 190)
                }
                canvas.drawRoundRect(rect, radius, radius, strokePaint)
            }
            NoteStyle.TAPED -> {
                val radius = 4 * density
                val shadowOffset = 8 * density
                canvas.drawRoundRect(
                    RectF(left + shadowOffset, top + shadowOffset, right + shadowOffset, bottom + shadowOffset),
                    radius,
                    radius,
                    shadowPaint
                )
                canvas.drawRoundRect(rect, radius, radius, notePaint)

                val tapeWidth = width * 0.34f
                val tapeHeight = 24 * density
                val tapeLeft = left + (width - tapeWidth) / 2f
                val tapeTop = top - tapeHeight / 2f
                val tapeRect = RectF(tapeLeft, tapeTop, tapeLeft + tapeWidth, tapeTop + tapeHeight)
                val tapePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(95, 255, 255, 255)
                }
                val tapeBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1 * density
                    color = Color.argb(65, 255, 255, 255)
                }
                canvas.drawRoundRect(tapeRect, 3 * density, 3 * density, tapePaint)
                canvas.drawRoundRect(tapeRect, 3 * density, 3 * density, tapeBorder)
            }
            NoteStyle.PINNED -> {
                val radius = 6 * density
                val shadowOffset = 8 * density
                canvas.drawRoundRect(
                    RectF(left + shadowOffset, top + shadowOffset, right + shadowOffset, bottom + shadowOffset),
                    radius,
                    radius,
                    shadowPaint
                )
                canvas.drawRoundRect(rect, radius, radius, notePaint)

                val pinCenterX = left + width / 2f
                val pinCenterY = top + (8 * density)
                val pinRadius = 11 * density
                val pinShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(95, 0, 0, 0) }
                canvas.drawCircle(pinCenterX + 3 * density, pinCenterY + 4 * density, pinRadius, pinShadow)
                val pinHead = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E56B6B") }
                canvas.drawCircle(pinCenterX, pinCenterY, pinRadius, pinHead)
                val highlight = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(170, 255, 255, 255) }
                canvas.drawCircle(pinCenterX - 3 * density, pinCenterY - 3 * density, 3 * density, highlight)
            }
            NoteStyle.HEADER_CARD -> {
                val radius = 18 * density
                val shadowOffset = 8 * density
                canvas.drawRoundRect(
                    RectF(left + shadowOffset, top + shadowOffset, right + shadowOffset, bottom + shadowOffset),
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
                val bandHeight = (innerPaddingFor(width, density) + (textSizeSp + 20) * density)
                val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = shiftToneForHeader(noteColor)
                }
                canvas.drawRect(left, top, right, top + bandHeight, bandPaint)
                val sepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(textColor, 36)
                    strokeWidth = 1f * density
                }
                canvas.drawLine(left, top + bandHeight, right, top + bandHeight, sepPaint)
                canvas.restore()
            }
            NoteStyle.LINED -> {
                val radius = 12 * density
                val shadowOffset = 8 * density
                canvas.drawRoundRect(
                    RectF(left + shadowOffset, top + shadowOffset, right + shadowOffset, bottom + shadowOffset),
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

                val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = shiftToneForHeader(noteColor)
                }
                canvas.drawRect(left, top, right, top + (18 * density), bandPaint)

                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(textColor, 95)
                }
                val dotCount = 5
                val stepX = width / (dotCount + 1)
                for (i in 1..dotCount) {
                    canvas.drawCircle(left + stepX * i, top + (9 * density), 2.5f * density, dotPaint)
                }

                val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(textColor, 42)
                    strokeWidth = 1f * density
                }
                val lineSpacing = (textSizeSp + 12f) * density
                var lineY = top + (42 * density)
                while (lineY < bottom - (12 * density)) {
                    canvas.drawLine(left + (14 * density), lineY, right - (14 * density), lineY, linePaint)
                    lineY += lineSpacing
                }
                canvas.restore()
            }
        }
    }

    private fun innerPaddingFor(width: Float, density: Float): Float =
        (24 * density).coerceAtMost(width * 0.15f)

    /**
     * Dibuja un rectángulo con la esquina SUPERIOR IZQUIERDA doblada,
     * simulando la silueta de un post-it físico, más su sombra debajo.
     */
    private fun drawFoldedNoteShape(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        noteColor: Int,
        cornerFold: Float,
        density: Float
    ) {
        val right = left + width
        val bottom = top + height

        // --- Sombra general del post-it (drop shadow, offset hacia abajo/derecha) ---
        val shadowOffset = 10 * density
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(90, 0, 0, 0)
        }
        val shadowPath = Path().apply {
            moveTo(left + cornerFold + shadowOffset, top + shadowOffset)
            lineTo(right + shadowOffset, top + shadowOffset)
            lineTo(right + shadowOffset, bottom + shadowOffset)
            lineTo(left + shadowOffset, bottom + shadowOffset)
            lineTo(left + shadowOffset, top + cornerFold + shadowOffset)
            close()
        }
        canvas.drawPath(shadowPath, shadowPaint)

        // --- Sombra dentro del hueco del doblez (esquina superior izquierda) ---
        val foldShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(70, 0, 0, 0)
        }
        val foldShadowPath = Path().apply {
            moveTo(left, top)
            lineTo(left + cornerFold, top)
            lineTo(left, top + cornerFold)
            close()
        }
        canvas.drawPath(foldShadowPath, foldShadowPaint)

        // --- Cuerpo principal del post-it (con la esquina sup. izquierda cortada) ---
        val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = noteColor }
        val notePath = Path().apply {
            moveTo(left + cornerFold, top)
            lineTo(right, top)
            lineTo(right, bottom)
            lineTo(left, bottom)
            lineTo(left, top + cornerFold)
            close()
        }
        canvas.drawPath(notePath, notePaint)

        // --- La "doblez" en sí (triángulo más claro, reverso del papel) ---
        val foldColor = lightenColor(noteColor, 0.15f)
        val foldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = foldColor }
        val foldPath = Path().apply {
            moveTo(left + cornerFold, top)
            lineTo(left, top + cornerFold)
            lineTo(left + cornerFold, top + cornerFold)
            close()
        }
        canvas.drawPath(foldPath, foldPaint)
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
