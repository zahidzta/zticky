package org.zahidzta.project.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorPickerUtilsTest {

    @Test
    fun isTransparentDetectsZeroAlpha() {
        assertTrue(ColorPickerUtils.isTransparent(0x00000000L))
        assertTrue(ColorPickerUtils.isTransparent(0x00FFFFFFL))
        assertFalse(ColorPickerUtils.isTransparent(0xFF0B0B0FL))
        assertFalse(ColorPickerUtils.isTransparent(0x800B0B0FL))
    }

    @Test
    fun formatHexOutputsUppercaseRgb() {
        assertEquals("#0B0B0F", ColorPickerUtils.formatHex(0xFF0B0B0FL))
        assertEquals("#2F6FEE", ColorPickerUtils.formatHex(0xFF2F6FEEL))
        assertEquals("#FFFFFF", ColorPickerUtils.formatHex(0xFFFFFFFFL))
    }

    @Test
    fun parseHexSupportsHashAndRejectsInvalidInput() {
        assertEquals(0xFF2F6FEEL, ColorPickerUtils.parseHex("#2F6FEE"))
        assertEquals(0xFF2F6FEEL, ColorPickerUtils.parseHex("2f6fee"))
        assertEquals(0xFF000000L, ColorPickerUtils.parseHex("#000000"))
        assertNull(ColorPickerUtils.parseHex("#12345"))
        assertNull(ColorPickerUtils.parseHex("#ZZZZZZ"))
        assertNull(ColorPickerUtils.parseHex(""))
    }

    @Test
    fun hsvRoundTripPreservesPrimaryAndNeutralColors() {
        val samples = listOf(
            0xFFFF0000L,
            0xFF00FF00L,
            0xFF0000FFL,
            0xFFFFFFFFL,
            0xFF000000L,
            0xFF2F6FEEL,
            0xFFFFF59DL
        )
        samples.forEach { argb ->
            val hsv = ColorPickerUtils.argbToHsv(argb)
            val roundTrip = ColorPickerUtils.hsvToArgb(hsv[0], hsv[1], hsv[2])
            assertEquals(ColorPickerUtils.formatHex(argb), ColorPickerUtils.formatHex(roundTrip))
        }
    }
}
