package com.iquji.mobile.community.component.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance

/** 主操作底色不因深浅模式改变。强调文字、焦点和状态色针对实际表面独立校正。 */
internal class PresetPalette(
    val action: Long,
    val paper: Long,
    val ink: Long,
    val night: Long,
    val raised: Long,
    val bright: Long,
)

internal fun IqujiThemePreset.palette(): PresetPalette = when (this) {
    IqujiThemePreset.Iquji -> PresetPalette(0xFF8C1C21, 0xFFF7F7F8, 0xFF1B1B20, 0xFF101013, 0xFF1C1C21, 0xFFFF9396)
    IqujiThemePreset.Linear -> PresetPalette(0xFF5155BB, 0xFFF7F8FA, 0xFF20212A, 0xFF101114, 0xFF191A20, 0xFFA9B0FF)
    IqujiThemePreset.Glassmorphism -> PresetPalette(0xFF8A5022, 0xFFF9EAD2, 0xFF3A281C, 0xFF201811, 0xFF312418, 0xFFFFC17F)
    IqujiThemePreset.LiquidGlass -> PresetPalette(0xFF095B94, 0xFFE0F3FF, 0xFF122941, 0xFF071828, 0xFF102E49, 0xFF82D8FF)
    IqujiThemePreset.Aurora -> PresetPalette(0xFF076559, 0xFFE6F4F4, 0xFF172741, 0xFF101731, 0xFF1B2542, 0xFF79F4CE)
    IqujiThemePreset.Claymorphism -> PresetPalette(0xFFA13269, 0xFFFFECF4, 0xFF40243D, 0xFF26182C, 0xFF38253C, 0xFFFFACDB)
    IqujiThemePreset.Neumorphism -> PresetPalette(0xFF35578A, 0xFFE2EAF4, 0xFF1A2E45, 0xFF222E40, 0xFF222E40, 0xFFA9CEFF)
    IqujiThemePreset.Cyberpunk -> PresetPalette(0xFF96306B, 0xFFE5F9FC, 0xFF1B1139, 0xFF09071B, 0xFF170F30, 0xFF4FF6F4)
    IqujiThemePreset.Pixel -> PresetPalette(0xFF7443B4, 0xFFECEBFF, 0xFF241C4C, 0xFF101334, 0xFF202556, 0xFFFFDA4B)
    IqujiThemePreset.Y2K -> PresetPalette(0xFF852379, 0xFFF7EBFC, 0xFF392041, 0xFF1C102F, 0xFF322044, 0xFFFFA1EB)
    IqujiThemePreset.HandDrawn -> PresetPalette(0xFF754421, 0xFFF8F0DF, 0xFF352A20, 0xFF211B16, 0xFF30271C, 0xFFFFCC89)
    IqujiThemePreset.DarkLuxury -> PresetPalette(0xFF785423, 0xFFF5EDE1, 0xFF28201B, 0xFF100E0C, 0xFF201B18, 0xFFEAC790)
    IqujiThemePreset.Bento -> PresetPalette(0xFF365B20, 0xFFF1F2E9, 0xFF222A18, 0xFF10170F, 0xFF212921, 0xFFD1F573)
    IqujiThemePreset.NeoBrutalism -> PresetPalette(0xFF124ABB, 0xFFFFF4D1, 0xFF161519, 0xFF19181D, 0xFF27252D, 0xFFFFDF54)
    IqujiThemePreset.Swiss -> PresetPalette(0xFFBB251A, 0xFFF7F7F5, 0xFF111111, 0xFF0B0B0B, 0xFF181818, 0xFFFF8D81)
    IqujiThemePreset.Editorial -> PresetPalette(0xFF97391D, 0xFFF7F0E6, 0xFF342A24, 0xFF171312, 0xFF29221F, 0xFFFFAC92)
}

/** 选择纯白或纯黑字，在任意不透明填色上保持至少 4.5:1。 */
public fun contrastingContentColor(fill: Color): Color = if (fill.luminance() < 0.179f) Color.White else Color.Black

internal fun mix(base: Color, other: Color, weight: Float): Color = other.copy(alpha = weight).compositeOver(base)

private const val ClearSurfaceAlpha = 0.88f
private const val ClearElevatedAlpha = 0.94f

internal fun presetColors(preset: IqujiThemePreset, dark: Boolean, customAccent: Color?): ThemeColors {
    val palette = preset.palette()
    val canvas = Color(if (dark) palette.night else palette.paper)
    val surface = when {
        dark -> Color(palette.raised)
        preset == IqujiThemePreset.Neumorphism -> canvas
        else -> mix(canvas, Color.White, 0.70f)
    }
    val ink = if (dark) mix(Color.White, canvas, 0.05f) else Color(palette.ink)
    val action = customAccent?.takeUnless { it == Color.Unspecified }?.copy(alpha = 1f) ?: Color(palette.action)
    val base = ThemeColorDefaults.derive(action, dark, canvas, surface, ink)
    val onAction = contrastingContentColor(action)
    val tone = if (dark) Color.White else Color.Black
    // 最通透的一层按反向极端底图计算，并给表面明暗渐变与顶部高光留出叠色余量。
    fun glassBoundary(fill: Color, alpha: Float): Color =
        mix(fill.copy(alpha = alpha).compositeOver(tone), tone, 0.09f)
    val backdrops = listOf(
        canvas, surface, base.controlFill, base.surfaceElevated, base.surfaceMuted,
        glassBoundary(surface, ClearSurfaceAlpha), glassBoundary(base.surfaceElevated, ClearElevatedAlpha),
    )
    val boundary = if (dark) backdrops.maxOf { it.luminance() } else backdrops.minOf { it.luminance() }

    // 对齐前景与最难辨认的一层，同时为叠在选中底色上的文字留出余量。
    fun readable(color: Color, target: Float = 5.6f): Color {
        fun passes(value: Color): Boolean {
            val fg = value.luminance()
            return if (dark) fg + 0.05f >= target * (boundary + 0.05f) else boundary + 0.05f >= target * (fg + 0.05f)
        }
        if (passes(color)) return color
        var low = 0f
        var high = 1f
        repeat(8) {
            val mid = (low + high) / 2
            if (passes(mix(color, tone, mid))) high = mid else low = mid
        }
        return mix(color, tone, high)
    }

    val accent = readable(if (dark && (customAccent == null || customAccent == Color.Unspecified)) Color(palette.bright) else action)
    val edge = when (preset) {
        IqujiThemePreset.NeoBrutalism, IqujiThemePreset.Pixel -> ink
        IqujiThemePreset.HandDrawn -> ink.copy(alpha = 0.86f)
        IqujiThemePreset.Swiss -> ink.copy(alpha = 0.54f)
        IqujiThemePreset.Cyberpunk, IqujiThemePreset.DarkLuxury, IqujiThemePreset.Y2K -> accent.copy(alpha = 0.52f)
        IqujiThemePreset.Glassmorphism, IqujiThemePreset.LiquidGlass -> Color.White.copy(alpha = if (dark) 0.35f else 0.84f)
        else -> base.hairline
    }
    val glassAlpha = when (preset) {
        IqujiThemePreset.LiquidGlass -> ClearSurfaceAlpha
        IqujiThemePreset.Glassmorphism -> 0.90f
        else -> 0.92f
    }
    return base.copy(
        muted = readable(mix(ink, surface, 0.32f)),
        subtle = readable(mix(ink, surface, 0.46f), 5f),
        accent = accent,
        accentStrong = mix(accent, tone, 0.15f),
        accentContrast = contrastingContentColor(accent),
        accentSoft = accent.copy(alpha = if (dark) 0.12f else 0.09f),
        actionPrimary = action,
        actionContent = onAction,
        actionPressed = mix(action, if (onAction == Color.White) Color.Black else Color.White, 0.15f),
        info = readable(base.info),
        positive = readable(base.positive),
        warning = readable(base.warning),
        critical = readable(base.critical),
        hairline = edge,
        hairlineStrong = readable(mix(surface, ink, 0.46f), 3.2f),
        disabledInk = readable(mix(surface, ink, 0.52f), 3.3f),
        disabledFill = mix(surface, ink, 0.08f),
        glassSurface = surface.copy(alpha = glassAlpha),
        glassElevated = base.surfaceElevated.copy(alpha = ClearElevatedAlpha + (glassAlpha - ClearSurfaceAlpha) * 0.5f),
        glassOverlay = base.surfaceElevated.copy(alpha = 0.98f),
        glassEdgeHighlight = Color.White.copy(alpha = if (dark) 0.06f else 0.68f),
    )
}

/** 材质只调整半透明表面，保留风格主色与宿主覆盖的文字、状态色。 */
internal fun ThemeConfig.surfaceColors(colors: ThemeColors): ThemeColors {
    if (!allowsTransparency) {
        return colors.copy(
            glassSurface = colors.surface.copy(alpha = 1f),
            glassElevated = colors.surfaceElevated.copy(alpha = 1f),
            glassOverlay = colors.surfaceElevated.copy(alpha = 1f),
            glassEdgeHighlight = Color.Transparent,
        )
    }
    if (surfaceStyle == SurfaceStyle.Minimal) return colors
    val clear = surfaceStyle == SurfaceStyle.Glass
    return colors.copy(
        glassSurface = colors.surface.copy(alpha = if (clear) ClearSurfaceAlpha else 0.93f),
        glassElevated = colors.surfaceElevated.copy(alpha = if (clear) ClearElevatedAlpha else 0.96f),
        glassOverlay = colors.surfaceElevated.copy(alpha = if (clear) 0.96f else 0.98f),
        glassEdgeHighlight = Color.White.copy(
            alpha = if (colors.isDark) (if (clear) 0.08f else 0.04f) else (if (clear) 0.84f else 0.45f),
        ),
    )
}
