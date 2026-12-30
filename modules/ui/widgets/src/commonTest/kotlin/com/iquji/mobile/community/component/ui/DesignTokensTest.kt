package com.iquji.mobile.community.component.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.iquji.mobile.community.component.theme.IqujiThemePreset
import com.iquji.mobile.community.component.theme.ThemeColorDefaults
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesignTokensTest {
    @Test
    fun statusMessagesAndSwitchThumbsRemainLegibleAfterComposition() {
        fun contrast(foreground: Color, background: Color): Float {
            val fg = foreground.compositeOver(background).luminance()
            val bg = background.luminance()
            return (maxOf(fg, bg) + 0.05f) / (minOf(fg, bg) + 0.05f)
        }
        val failures = mutableListOf<String>()
        for (preset in IqujiThemePreset.entries) {
            for (dark in listOf(false, true)) {
                val tokens = ThemeColorDefaults.forPreset(preset, dark)
                for (tone in IqujiStatusTone.entries) {
                    val status = statusColors(tokens, tone)
                    for (surface in listOf(tokens.surface, tokens.canvas, tokens.surfaceElevated)) {
                        val ratio = contrast(status.content, status.container.compositeOver(surface))
                        if (ratio < 4.5f) failures += "${preset.id} dark=$dark $tone $ratio"
                    }
                }
                for (accent in listOf(null, Color.White, Color.Black, Color.Yellow)) {
                    val colors = IqujiToggleDefaults.switchColors(ThemeColorDefaults.forPreset(preset, dark, accent))
                    for (track in listOf(colors.activeTrackColor, colors.inactiveTrackColor)) {
                        val ratio = contrast(colors.thumbColor, track)
                        if (ratio < 3f) failures += "${preset.id} dark=$dark switch $accent $ratio"
                    }
                }
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    @Test
    fun derivesLightAndDarkNeutralTokensFromAccent() {
        val lightDerived = ThemeColorDefaults.derive(accent = Color(0xFFCF2634), isDark = false)
        val darkDerived = ThemeColorDefaults.derive(accent = Color(0xFFE4515D), isDark = true)

        assertFalse(lightDerived.isDark)
        assertTrue(darkDerived.isDark)
        assertEquals(Color(0xFFCF2634), lightDerived.accent)
        assertEquals(Color(0xFFE4515D), darkDerived.accent)
        assertTrue(lightDerived.glassSurface.alpha in 0.6f..0.85f)
        assertTrue(darkDerived.glassSurface.alpha in 0.6f..0.85f)
    }

    @Test
    fun keepsMonochromeGlassAlphaBalancedAcrossModes() {
        val light = ThemeColorDefaults.light()
        val dark = ThemeColorDefaults.dark()
        assertTrue(light.hairline.alpha < light.hairlineStrong.alpha)
        assertTrue(dark.hairline.alpha < dark.hairlineStrong.alpha)
        assertTrue(light.glassElevated.alpha > light.glassSurface.alpha)
        assertTrue(dark.glassElevated.alpha > dark.glassSurface.alpha)
    }
}
