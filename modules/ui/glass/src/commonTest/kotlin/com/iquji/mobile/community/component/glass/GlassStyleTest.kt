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
}
