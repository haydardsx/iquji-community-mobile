package com.iquji.mobile.community.component.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** 基础表面、语义前景、状态和主操作令牌，配套明暗模式独立解析。 */
@Immutable
public data class ThemeColors(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceSubtle: Color,
    val surfaceMuted: Color,
    val controlFill: Color,
    val controlTint: Color,
    val controlPressed: Color,
    val glassSurface: Color,
    val glassElevated: Color,
    val glassOverlay: Color,
    val glassEdgeHighlight: Color,
    val hairline: Color,
    val hairlineStrong: Color,
    val ink: Color,
    val muted: Color,
    val subtle: Color,
    val accent: Color,
    val accentStrong: Color,
    val accentContrast: Color,
    val accentSoft: Color,
    val info: Color,
    val positive: Color,
    val warning: Color,
    val critical: Color,
    val scrim: Color,
    val disabledInk: Color,
    val disabledFill: Color,
    val actionPrimary: Color = accent,
    val actionPressed: Color = accentStrong,
    val actionContent: Color = accentContrast,
)

/** 标准浅色、深色与宿主定制派生色板工厂。 */
public object ThemeColorDefaults {
    public val BrandRedLight: Color = Color(0xFF8C1C21)
    public val BrandRedDark: Color = Color(0xFFFF9396)

    public fun forPreset(
        preset: IqujiThemePreset,
        isDark: Boolean,
        accentColor: Color? = null,
    ): ThemeColors = presetColors(preset, isDark, accentColor)

    public fun light(accent: Color = BrandRedLight): ThemeColors {
        val accentContrast = contrastingContentColor(accent)
        val accentStrong = blendToward(accent, Color.Black, 0.16f)
        return ThemeColors(
            isDark = false,
            canvas = Color(0xFFF6F6F4),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            surfaceSubtle = Color(0xFFF1F1EE),
            surfaceMuted = Color(0xFFE7E8E4),
            controlFill = Color(0xFFF3F3F1),
            controlTint = Color(0x0D141619),
            controlPressed = Color(0x16141619),
            glassSurface = Color(0xB8FFFFFF),
            glassElevated = Color(0xD6FFFFFF),
            glassOverlay = Color(0xE8FFFFFF),
            glassEdgeHighlight = Color(0xF0FFFFFF),
            hairline = Color(0x14141619),
            hairlineStrong = Color(0x22141619),
            ink = Color(0xFF18191C),
            muted = Color(0xFF636871),
            subtle = Color(0xFF8E939D),
            accent = accent,
            accentStrong = accentStrong,
            accentContrast = accentContrast,
            accentSoft = accent.copy(alpha = 0.10f),
            info = Color(0xFF1D4E89),
            positive = Color(0xFF237A4B),
            warning = Color(0xFF9E610E),
            critical = Color(0xFFC22D38),
            scrim = Color(0x47101216),
            disabledInk = Color(0xFFAEB3BC),
            disabledFill = Color(0xFFF2F2EF),
        )
    }

    public fun dark(accent: Color = BrandRedDark): ThemeColors {
        val accentContrast = contrastingContentColor(accent)
        val accentStrong = blendToward(accent, Color.White, 0.14f)
        return ThemeColors(
            isDark = true,
            canvas = Color(0xFF0E0F12),
            surface = Color(0xFF17191E),
            surfaceElevated = Color(0xFF20232A),
            surfaceSubtle = Color(0xFF1E2026),
            surfaceMuted = Color(0xFF2A2D35),
            controlFill = Color(0xFF22252C),
            controlTint = Color(0x16FFFFFF),
            controlPressed = Color(0x24FFFFFF),
            glassSurface = Color(0xB01B1D23),
            glassElevated = Color(0xCC22252D),
            glassOverlay = Color(0xE023262E),
            glassEdgeHighlight = Color(0x38FFFFFF),
            hairline = Color(0x1AFFFFFF),
            hairlineStrong = Color(0x2BFFFFFF),
            ink = Color(0xFFF2F3F5),
            muted = Color(0xFFA7ACB6),
            subtle = Color(0xFF7B808B),
            accent = accent,
            accentStrong = accentStrong,
            accentContrast = accentContrast,
            accentSoft = accent.copy(alpha = 0.16f),
            info = Color(0xFF9AC2FA),
            positive = Color(0xFF63C991),
            warning = Color(0xFFE9AF58),
            critical = Color(0xFFE7727D),
            scrim = Color(0x70060709),
            disabledInk = Color(0xFF565B64),
            disabledFill = Color(0xFF1B1D23),
        )
    }

    /** 依据自定义背景、表面、前景色与强调色按视觉层级自动派生全套玻璃与状态 Token。 */
    public fun derive(
        accent: Color,
        isDark: Boolean,
        canvas: Color? = null,
        surface: Color? = null,
        ink: Color? = null,
        critical: Color? = null,
    ): ThemeColors {
        val base = if (isDark) dark(accent) else light(accent)
        val resolvedCanvas = canvas ?: base.canvas
        val resolvedSurface = surface ?: base.surface
        val resolvedInk = ink ?: base.ink
        val resolvedCritical = critical ?: base.critical
        return base.copy(
            canvas = resolvedCanvas,
            surface = resolvedSurface,
            surfaceElevated = if (isDark) blendToward(resolvedSurface, Color.White, 0.06f) else resolvedSurface,
            surfaceSubtle = blendToward(resolvedSurface, resolvedInk, if (isDark) 0.06f else 0.03f),
            surfaceMuted = blendToward(resolvedSurface, resolvedInk, if (isDark) 0.11f else 0.06f),
            controlFill = blendToward(resolvedSurface, resolvedInk, if (isDark) 0.09f else 0.04f),
            controlTint = resolvedInk.copy(alpha = if (isDark) 0.09f else 0.055f),
            controlPressed = resolvedInk.copy(alpha = if (isDark) 0.15f else 0.095f),
            glassSurface = resolvedSurface.copy(alpha = if (isDark) 0.72f else 0.74f),
            glassElevated = (if (isDark) blendToward(resolvedSurface, Color.White, 0.05f) else resolvedSurface)
                .copy(alpha = if (isDark) 0.80f else 0.84f),
            glassOverlay = (if (isDark) blendToward(resolvedSurface, Color.White, 0.06f) else resolvedSurface)
                .copy(alpha = if (isDark) 0.88f else 0.91f),
            hairline = resolvedInk.copy(alpha = if (isDark) 0.11f else 0.08f),
            hairlineStrong = resolvedInk.copy(alpha = if (isDark) 0.18f else 0.14f),
            ink = resolvedInk,
            muted = resolvedInk.copy(alpha = if (isDark) 0.68f else 0.64f),
            subtle = resolvedInk.copy(alpha = if (isDark) 0.48f else 0.46f),
            critical = resolvedCritical,
            disabledInk = resolvedInk.copy(alpha = 0.36f),
            disabledFill = blendToward(resolvedSurface, resolvedInk, 0.03f),
        )
    }

    private fun blendToward(base: Color, target: Color, ratio: Float): Color {
        val clamped = ratio.coerceIn(0f, 1f)
        val inv = 1f - clamped
        return Color(
            red = base.red * inv + target.red * clamped,
            green = base.green * inv + target.green * clamped,
            blue = base.blue * inv + target.blue * clamped,
            alpha = 1f,
        )
    }
}
