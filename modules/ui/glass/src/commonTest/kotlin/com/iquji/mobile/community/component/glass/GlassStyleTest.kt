package com.iquji.mobile.community.component.glass

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GlassStyleTest {
    @Test
    fun shadowSpecsIncreaseElevationStrictly() {
        val levels = listOf(ShadowLevel.None, ShadowLevel.Subtle, ShadowLevel.Raised, ShadowLevel.Floating)
        val elevations = levels.map { ShadowDefaults.spec(it).elevation.value }
        for (i in 1 until elevations.size) {
            assertTrue(elevations[i] > elevations[i - 1])
        }
    }

    @Test
    fun darkModeShadowAlphasStayStrongerThanLightMode() {
        val light = resolvedShadowAlpha(isDark = false, level = ShadowLevel.Floating)
        val dark = resolvedShadowAlpha(isDark = true, level = ShadowLevel.Floating)
        assertTrue(dark.first > light.first)
        assertTrue(dark.second > light.second)
    }

    @Test
    fun fallbackGlassTintRaisesOpacityWhenBlurIsUnavailable() {
        val translucent = Color.White.copy(alpha = 0.62f)
        val withBlur = resolvedGlassTint(translucent, isDark = false, blurActive = true)
        val withoutBlur = resolvedGlassTint(translucent, isDark = false, blurActive = false)
        assertTrue(withBlur.alpha in 0.61f..0.63f)
        assertTrue(withoutBlur.alpha >= 0.895f)
    }

    @Test
    fun opaqueFallbackPreservesCustomTintWithoutExposingUnderlyingContent() {
        for (dark in listOf(false, true)) {
            val surface = (if (dark) Color.Black else Color.White).copy(alpha = 0.8f)
            val color = resolvedGlassTint(Color.Red.copy(alpha = 0.5f), dark, blurActive = false, opaqueSurface = surface)
            assertEquals(1f, color.alpha)
            assertTrue(color.red > color.green)
            assertTrue(if (dark) color.red in 0.49f..0.51f else color.green in 0.49f..0.51f)
        }
    }
}
