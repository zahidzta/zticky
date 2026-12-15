package org.zahidzta.project.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.view.WindowManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.zahidzta.project.data.local.entity.NoteStyle
import org.zahidzta.project.data.local.entity.StickyNotePosition
import org.zahidzta.project.data.local.entity.WallpaperPosition

class WallpaperApplier(private val context: Context) {

    /** Genera el bitmap sin aplicarlo — usado para la vista previa. */
    suspend fun generatePreview(
        title: String,
        tasks: List<String>,
        fontFamily: String,
        textSizeSp: Float,
        stickyNotePosition: StickyNotePosition,
        pageBackgroundColor: Long = 0xFF0B0B0FL,
        noteColor: Long = 0xFF1A1A2EL,
        textColor: Long = 0xFFF2F2F5L,
        noteStyle: NoteStyle = NoteStyle.FOLDED
    ): Bitmap = withContext(Dispatchers.Default) {
        val (width, height) = resolveScreenSize()
        WallpaperGenerator.generate(
            context = context,
            title = title,
            tasks = tasks,
            fontFamily = fontFamily,
            textSizeSp = textSizeSp,
            stickyNotePosition = stickyNotePosition,
            width = width,
            height = height,
            pageBackgroundColor = pageBackgroundColor,
            noteColor = noteColor,
            textColor = textColor,
            noteStyle = noteStyle
        )
    }

    /** Aplica un bitmap ya generado como wallpaper real del sistema. */
    suspend fun apply(bitmap: Bitmap, position: WallpaperPosition) = withContext(Dispatchers.IO) {
        val manager = WallpaperManager.getInstance(context)
        val flags = when (position) {
            WallpaperPosition.LOCK_SCREEN -> WallpaperManager.FLAG_LOCK
            WallpaperPosition.HOME_SCREEN -> WallpaperManager.FLAG_SYSTEM
            WallpaperPosition.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
        }
        manager.setBitmap(bitmap, null, true, flags)
    }

    private fun resolveScreenSize(): Pair<Int, Int> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val windowManager = context.getSystemService(WindowManager::class.java)
            val bounds = windowManager?.currentWindowMetrics?.bounds
            if (bounds != null && bounds.width() > 0 && bounds.height() > 0) {
                return bounds.width() to bounds.height()
            }
        }
        val displayMetrics = context.resources.displayMetrics
        return displayMetrics.widthPixels.coerceAtLeast(1) to displayMetrics.heightPixels.coerceAtLeast(1)
    }
}
