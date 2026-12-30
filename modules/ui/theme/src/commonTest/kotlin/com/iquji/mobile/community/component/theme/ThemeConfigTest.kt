package com.iquji.mobile.community.component.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ThemeConfigTest {
    @Test
    fun systemSettingsCanOnlyReduceEffectsAndDoNotOverwritePreferences() {
        val host = ThemeConfig(surfaceStyle = SurfaceStyle.Glass, preset = IqujiThemePreset.LiquidGlass)
        val restricted = SystemAppearance(true, true).applyTo(host, dark = true)
        assertTrue(restricted.darkTheme)
        assertTrue(restricted.reducedMotion)
        assertFalse(restricted.allowsTransparency)
        assertEquals(1f, restricted.styleTokens().pressScale)
        assertFalse(restricted.styleTokens().frosted)
        val standard = SystemAppearance(false)
        assertEquals(restricted, standard.applyTo(restricted, dark = true))
        assertEquals(host, standard.applyTo(host, dark = false))
        assertTrue(host.allowsTransparency)
        assertFalse(host.reducedMotion)
    }

    @Test
    fun typographyPresetScalesFontSizeAndLineHeight() {
        val standard = ThemeTypographyDefaults.build(TypographyConfig(sizePreset = TextSizePreset.Standard))
        val large = ThemeTypographyDefaults.build(TypographyConfig(sizePreset = TextSizePreset.Large))
        val compact = ThemeTypographyDefaults.build(TypographyConfig(sizePreset = TextSizePreset.Compact))
        assertTrue(large.bodyMedium.fontSize.value > standard.bodyMedium.fontSize.value)
        assertTrue(compact.bodyMedium.fontSize.value < standard.bodyMedium.fontSize.value)
        assertTrue(large.titleLarge.lineHeight.value > standard.titleLarge.lineHeight.value)
    }

    @Test
    fun derivedColorsMaintainLightAndDarkHierarchy() {
        val accent = Color(0xFF1D4E89)
        val light = ThemeColorDefaults.derive(accent = accent, isDark = false)
        val dark = ThemeColorDefaults.derive(accent = accent, isDark = true)
        assertFalse(light.isDark)
        assertTrue(dark.isDark)
        assertEquals(accent, light.accent)
        assertTrue(light.glassOverlay.alpha > light.glassSurface.alpha)
        assertTrue(dark.hairlineStrong.alpha > dark.hairline.alpha)
    }

    @Test
    fun spacingAndReducedMotionWorkPredictably() {
        val compact = SpacingDefaults.tokens(SpacingPreset.Compact)
        val relaxed = SpacingDefaults.tokens(SpacingPreset.Relaxed)
        assertTrue(compact.large.value < relaxed.large.value)
        val reduced = ThemeMotionSpecs.controlTween<Float>(durationMillis = 200, reducedMotion = true)
        assertEquals(1, reduced.durationMillis)
    }
}
