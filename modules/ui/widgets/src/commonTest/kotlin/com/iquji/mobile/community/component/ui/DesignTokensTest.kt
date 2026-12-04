package com.iquji.mobile.community.component.ui

import androidx.compose.ui.graphics.Color
import com.iquji.mobile.community.component.theme.ThemeColorDefaults
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesignTokensTest {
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
