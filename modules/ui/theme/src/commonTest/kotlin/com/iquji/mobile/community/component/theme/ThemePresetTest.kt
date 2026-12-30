package com.iquji.mobile.community.component.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThemePresetTest {
    @Test
    fun densityDoesNotShrinkTargetsAndInvalidTypeScalesRecover() {
        val invalid = TypographyConfig(
            customScale = Float.NaN,
            lineHeightMultiplier = Float.NEGATIVE_INFINITY,
            letterSpacingMultiplier = Float.POSITIVE_INFINITY,
        )
        assertEquals(ThemeTypographyDefaults.build(), ThemeTypographyDefaults.build(invalid))
        val compact = TypographyConfig(
            customScale = 0.6f,
            sizePreset = TextSizePreset.Compact,
            stylePreset = TypographyStylePreset.Compact,
            lineHeightMultiplier = 0.5f,
        )
        for (preset in IqujiThemePreset.entries) {
            val config = ThemeConfig(preset = preset, typography = compact)
            val type = config.presetTypography()
            assertTrue(type.labelSmall.fontSize.value >= 11f)
            for (text in listOf(type.bodySmall, type.bodyMedium, type.bodyLarge, type.labelSmall)) {
                assertTrue(text.lineHeight.value >= text.fontSize.value * 1.3f)
            }
            val gaps = SpacingPreset.entries.map { density ->
                val resolved = config.copy(spacingPreset = density)
                val style = resolved.styleTokens()
                assertEquals(48.dp, style.minimumTouchTarget)
                resolved.presetSpacing(style).medium
            }
            assertTrue(gaps.zipWithNext().all { (a, b) -> a < b })
            val badStroke = config.copy(glass = GlassConfig(hairlineWidth = Dp.Unspecified))
            assertEquals(config.styleTokens().strokeWidth, badStroke.styleTokens().strokeWidth)
        }
    }

    @Test
    fun shadowsCanBeDisabledAndRaisedIndependentlyOfMaterialAndRadius() {
        for (preset in IqujiThemePreset.entries) {
            val base = ThemeConfig(preset = preset, cornerRadius = 6.dp, surfaceStyle = SurfaceStyle.Solid)
            val flat = base.copy(shadowIntensity = 0).styleTokens()
            assertEquals(0f, flat.elevationScale)
            assertEquals(0.dp, flat.shadowOffset)
            assertEquals(flat, base.copy(shadowIntensity = -1).styleTokens())
            val raised = base.copy(shadowIntensity = 10).styleTokens()
            assertTrue(raised.elevationScale > 0f || raised.shadowOffset > 0.dp)
            assertEquals(raised, base.copy(shadowIntensity = 11).styleTokens())
            assertEquals(flat.radii, raised.radii)
            assertEquals(flat.frosted, raised.frosted)
        }
    }

    @Test
    fun idsAreStableAndUnknownSettingsRecover() {
        val ids = listOf(
            "iquji", "linear", "glassmorphism", "liquid-glass", "aurora", "claymorphism", "neumorphism",
            "cyberpunk", "pixel", "y2k", "hand-drawn", "dark-luxury", "bento", "neo-brutalism", "swiss", "editorial",
        )
        assertEquals(ids, IqujiThemePreset.entries.map { it.id })
        for (id in ids) assertEquals(id, IqujiThemePreset.fromId(id).id)
        for (invalid in listOf(null, "future", "", "constructor")) {
            assertEquals(IqujiThemePreset.Iquji, IqujiThemePreset.fromId(invalid))
        }
        assertEquals(IqujiThemePreset.Iquji, ThemeConfig().preset)
    }

    @Test
    fun primaryActionAndReadableAccentsHaveSeparateRoles() {
        for (dark in listOf(false, true)) {
            val colors = ThemeColorDefaults.forPreset(IqujiThemePreset.Iquji, dark)
            assertEquals(Color(0xFF8C1C21), colors.actionPrimary)
            assertEquals(Color.White, colors.actionContent)
            val custom = ThemeColorDefaults.forPreset(IqujiThemePreset.Linear, dark, accentColor = Color.Yellow)
            assertEquals(Color.Yellow, custom.actionPrimary)
            assertEquals(Color.Black, custom.actionContent)
            assertTrue(contrast(custom.accent, custom.canvas) >= 4.5f)
            assertTrue(contrast(custom.actionContent, custom.actionPressed) >= 4.5f)
        }
    }

    @Test
    fun everyPresetKeepsTextAndEssentialBoundariesReadable() {
        val failures = mutableListOf<String>()
        for (preset in IqujiThemePreset.entries) {
            for (dark in listOf(false, true)) {
                val c = ThemeColorDefaults.forPreset(preset, dark)
                assertEquals(dark, c.isDark)
                fun check(name: String, fg: Color, bg: Color, ratio: Float = 4.5f) {
                    val actual = contrast(fg, bg)
                    if (actual < ratio) failures += "${preset.id} dark=$dark $name $actual"
                }
                for ((i, surface) in listOf(
                    c.canvas, c.surface, c.surfaceElevated, c.controlFill, c.surfaceMuted,
                    c.glassSurface.compositeOver(c.canvas), c.glassOverlay.compositeOver(c.surface),
                ).withIndex()) {
                    check("ink $i", c.ink, surface)
                    check("muted $i", c.muted, surface)
                    check("subtle $i", c.subtle, surface)
                    check("accent $i", c.accent, surface)
                    check("border $i", c.hairlineStrong, surface, 3f)
                }
                check("selection", c.accent, c.accentSoft.compositeOver(c.surface))
                check("action", c.actionContent, c.actionPrimary)
                check("pressed", c.actionContent, c.actionPressed)
                check("accent fill", c.accentContrast, c.accent)
                check("disabled", c.disabledInk, c.disabledFill, 3f)
                for (tone in listOf(c.info, c.critical, c.positive, c.warning)) {
                    check("status", tone, tone.copy(alpha = if (dark) 0.14f else 0.08f).compositeOver(c.surface))
                    check("solid tag", contrastingContentColor(tone), tone)
                }
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    @Test
    fun layoutRespectsExplicitPreferencesAndAccessibility() {
        val actions = mutableSetOf<Color>()
        for (preset in IqujiThemePreset.entries) {
            actions += ThemeColorDefaults.forPreset(preset, false).actionPrimary
            val config = ThemeConfig(
                preset = preset,
                typography = TypographyConfig(fontFamily = FontFamily.SansSerif),
                reducedMotion = true,
            )
            val style = config.styleTokens()
            assertEquals(1, style.controlDurationMillis)
            assertEquals(1, style.overlayDurationMillis)
            assertEquals(1f, style.pressScale)
            assertTrue(style.focusWidth >= 2.dp)
            assertEquals(FontFamily.SansSerif, config.presetTypography().titleSmall.fontFamily)
            val compact = config.copy(spacingPreset = SpacingPreset.Compact)
            assertTrue(compact.presetSpacing(style).large < config.presetSpacing(style).large)
            assertTrue(config.presetShapes(style).radii.panel >= 0.dp)
        }
        assertEquals(16, actions.size)
        assertTrue(ThemeConfig(preset = IqujiThemePreset.LiquidGlass).styleTokens().frosted)
        assertEquals(0.dp, ThemeConfig(preset = IqujiThemePreset.Swiss).styleTokens().radii.control)
    }

    @Test
    fun radiusOverridesScaleAndPreservesNestedShapesInEveryPreset() {
        for (preset in IqujiThemePreset.entries) {
            val config = ThemeConfig(preset = preset, cornerScale = 0.5f)
            val base = config.copy(cornerScale = 1f).styleTokens().radii
            assertEquals(base.panel * 0.5f, config.styleTokens().radii.panel)
            assertTrue(base.panel <= 20.dp)
            assertTrue(base.control <= base.panel)
            assertTrue(base.small <= base.control)
            for (radius in listOf(-2, 0, 8, 24, 32)) {
                val custom = config.copy(cornerRadius = radius.dp)
                val style = custom.styleTokens()
                val shapes = custom.presetShapes(style)
                val target = radius.coerceIn(0, 24).dp
                assertEquals(target, style.radii.control)
                assertEquals(target, style.radii.pill)
                assertEquals(target * 0.5f, style.radii.small)
                assertEquals(target * 1.5f, style.radii.panel)
                assertEquals(style.radii, shapes.radii)
                assertEquals(style.radii, custom.copy(spacingPreset = SpacingPreset.Relaxed).styleTokens().radii)
            }
            assertEquals(config.styleTokens().radii, config.copy(cornerRadius = Dp.Unspecified).styleTokens().radii)
        }
    }

    @Test
    fun translucentMaterialsPreserveLegibilityOverBlackAndWhite() {
        val failures = mutableListOf<String>()
        for (preset in IqujiThemePreset.entries) {
            for (dark in listOf(false, true)) {
                val palette = ThemeColorDefaults.forPreset(preset, dark)
                for (style in SurfaceStyle.entries) {
                    val c = ThemeConfig(preset = preset, darkTheme = dark, surfaceStyle = style).surfaceColors(palette)
                    val text = listOf(c.ink, c.muted, c.subtle, c.accent, c.info, c.positive, c.warning, c.critical)
                    for ((i, tint) in listOf(c.glassSurface, c.glassElevated, c.glassOverlay).withIndex()) {
                        for (backdrop in listOf(Color.Black, Color.White)) {
                            val surface = tint.compositeOver(backdrop)
                            val minText = text.minOf { contrast(it, surface) }
                            val edge = contrast(c.hairlineStrong, surface)
                            if (minText < 4.5f || edge < 3f) {
                                failures += "${preset.id} dark=$dark $style layer=$i text=$minText edge=$edge"
                            }
                        }
                    }
                }
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    @Test
    fun explicitMaterialsOverridePresetsAndRespectOpaqueFallback() {
        for (preset in IqujiThemePreset.entries) {
            val config = ThemeConfig(preset = preset)
            val followsGlass = preset == IqujiThemePreset.Glassmorphism || preset == IqujiThemePreset.LiquidGlass
            assertEquals(followsGlass, config.styleTokens().frosted)
            for (dark in listOf(false, true)) {
                val palette = ThemeColorDefaults.forPreset(preset, dark)
                assertEquals(palette, config.surfaceColors(palette))
                val glass = config.copy(surfaceStyle = SurfaceStyle.Glass)
                val frosted = config.copy(surfaceStyle = SurfaceStyle.Frosted)
                assertTrue(glass.styleTokens().frosted && frosted.styleTokens().frosted)
                assertTrue(glass.surfaceColors(palette).glassSurface.alpha < frosted.surfaceColors(palette).glassSurface.alpha)
                for (style in SurfaceStyle.entries) {
                    val opaque = config.copy(surfaceStyle = style, glass = GlassConfig(enabled = style == SurfaceStyle.Solid))
                    val colors = opaque.surfaceColors(palette)
                    assertTrue(!opaque.allowsTransparency)
                    assertTrue(!opaque.styleTokens().frosted)
                    assertEquals(1f, colors.glassSurface.alpha)
                    assertEquals(1f, colors.glassElevated.alpha)
                    assertEquals(1f, colors.glassOverlay.alpha)
                    assertEquals(0f, colors.glassEdgeHighlight.alpha)
                    assertEquals(palette.actionPrimary, colors.actionPrimary)
                }
            }
        }
    }

    @Test
    fun customAccentSupportsLightAndDarkColorsWithoutLosingContrast() {
        for (preset in IqujiThemePreset.entries) {
            for (dark in listOf(false, true)) {
                val default = ThemeColorDefaults.forPreset(preset, dark)
                assertEquals(default, ThemeColorDefaults.forPreset(preset, dark, Color.Unspecified))
                for (accent in listOf(Color.White, Color(0xFF757575), Color.Yellow, Color.Black, Color(0x551C8AB4))) {
                    val colors = ThemeColorDefaults.forPreset(preset, dark, accent)
                    assertEquals(accent.copy(alpha = 1f), colors.actionPrimary)
                    assertTrue(contrast(colors.actionContent, colors.actionPrimary) >= 4.5f)
                    assertTrue(contrast(colors.actionContent, colors.actionPressed) >= 4.5f)
                    assertTrue(contrast(colors.accent, colors.canvas) >= 4.5f)
                    assertTrue(contrast(colors.accent, colors.accentSoft.compositeOver(colors.surface)) >= 4.5f)
                }
            }
        }
    }

    private fun contrast(fg: Color, bg: Color): Float {
        val foreground = fg.compositeOver(bg).luminance()
        val background = bg.luminance()
        return (maxOf(foreground, background) + 0.05f) / (minOf(foreground, background) + 0.05f)
    }
}
