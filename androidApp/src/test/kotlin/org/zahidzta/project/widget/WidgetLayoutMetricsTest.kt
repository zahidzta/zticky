package org.zahidzta.project.widget

import org.junit.Assert.assertTrue
import org.junit.Test
import org.zahidzta.project.data.local.entity.NoteStyle

class WidgetLayoutMetricsTest {

    @Test
    fun foldedPostItClearsFoldAndRotationAcrossAllWidgetSizes() {
        val sizes = listOf(
            120f to 120f,
            220f to 220f,
            360f to 150f,
            360f to 420f
        )

        sizes.forEach { (widthDp, heightDp) ->
            val metrics = WidgetShapeBitmapRenderer.computeMetrics(
                widthDp = widthDp,
                heightDp = heightDp,
                noteStyle = NoteStyle.FOLDED,
                isTransparentBg = true
            )
            assertTrue(
                "Bitmap side exceeded 380px for ${widthDp}x${heightDp}",
                maxOf(metrics.bmpWidth, metrics.bmpHeight) <= 380
            )
            assertTrue(
                "contentTopDp (${metrics.contentTopDp}) must clear fold (${metrics.foldDp}) + rotation (${metrics.rotationDropDp}) for ${widthDp}x${heightDp}",
                metrics.contentTopDp >= metrics.insetTopDp + metrics.foldDp + metrics.rotationDropDp + 8f
            )
        }
    }
}
