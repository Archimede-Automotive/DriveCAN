package com.archimede.drivecan

import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Test

class GtPaletteTest {
    private fun luminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val s = ((argb shr shift) and 255L) / 255.0
            return if (s <= 0.04045) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }
    private fun assertContrast(fg: Long, bg: Long) {
        val a = luminance(fg)
        val b = luminance(bg)
        val ratio = (maxOf(a,b) + 0.05) / (minOf(a,b) + 0.05)
        assertTrue("Contrast $ratio for $fg on $bg", ratio >= 4.5)
    }
    @Test fun normalTextOnGtPanelsAndControls() {
        val backgrounds = listOf(GtPalette.NIGHT, GtPalette.PANEL_TOP, GtPalette.PANEL_BOTTOM, GtPalette.TILE_TOP)
        val text = listOf(GtPalette.TEXT, GtPalette.SECONDARY, GtPalette.ALERT, GtPalette.GREEN, GtPalette.AMBER)
        for (bg in backgrounds) for (fg in text) assertContrast(fg,bg)
        assertContrast(GtPalette.TEXT, GtPalette.SELECTED_TOP)
        assertContrast(GtPalette.NIGHT, GtPalette.ALERT)
        assertContrast(GtPalette.NIGHT, GtPalette.SECONDARY)
    }
}
