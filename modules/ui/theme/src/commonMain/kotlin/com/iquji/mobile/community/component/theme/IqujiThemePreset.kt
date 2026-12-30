package com.iquji.mobile.community.component.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.shape.CornerRadiiTokens

/** 风格与明暗模式互相独立。偏好存稳定的 [id]，不保存枚举序号。 */
public enum class IqujiThemePreset(public val id: String) {
    Iquji("iquji"),
    Linear("linear"),
    Glassmorphism("glassmorphism"),
    LiquidGlass("liquid-glass"),
    Aurora("aurora"),
    Claymorphism("claymorphism"),
    Neumorphism("neumorphism"),
    Cyberpunk("cyberpunk"),
    Pixel("pixel"),
    Y2K("y2k"),
    HandDrawn("hand-drawn"),
    DarkLuxury("dark-luxury"),
    Bento("bento"),
    NeoBrutalism("neo-brutalism"),
    Swiss("swiss"),
    Editorial("editorial");

    public companion object {
        public fun fromId(id: String?): IqujiThemePreset = entries.firstOrNull { it.id == id } ?: Iquji
    }
}

/** 普通表面、按钮、浮层共享的描边、光影和动效参数。 */
@Immutable
public data class ThemeStyleTokens(
    val preset: IqujiThemePreset,
    val radii: CornerRadiiTokens,
    val strokeWidth: Dp,
    val focusWidth: Dp,
    val elevationScale: Float,
    val shadowOffset: Dp,
    val controlDurationMillis: Int,
    val overlayDurationMillis: Int,
    val pressScale: Float,
    val gapScale: Float,
    val light: Color,
    val shade: Color,
    val frosted: Boolean,
) {
    /** 紧凑密度只压缩留白，不缩小可操作区域。 */
    public val minimumTouchTarget: Dp get() = 48.dp
}

/** 避免在不同组件里重复判断品牌、密度与表面材质。 */
internal fun ThemeConfig.styleTokens(): ThemeStyleTokens {
    fun style(
        control: Int,
        panel: Int,
        light: Long,
        shade: Long,
        stroke: Float = 0.75f,
        elevation: Float = 1f,
        offset: Int = 0,
        duration: Int = 160,
        press: Float = 0.97f,
        gap: Float = 1f,
        pill: Int = 999,
        frosted: Boolean = false,
    ): ThemeStyleTokens {
        val width = glass.hairlineWidth.takeIf { it.value.isFinite() && it >= 0.dp }?.times(stroke / 0.75f) ?: stroke.dp
        val radius = cornerRadius?.takeIf { it.value.isFinite() }?.value?.coerceIn(0f, 24f)
        val scale = if (cornerScale.isFinite()) cornerScale.coerceAtLeast(0f) else 1f
        val panelRadius = radius?.times(1.5f) ?: (panel * scale)
        val intensity = shadowIntensity?.coerceIn(0, 10)
        val hard = preset == IqujiThemePreset.Pixel || preset == IqujiThemePreset.NeoBrutalism
        return ThemeStyleTokens(
            preset = preset,
            radii = CornerRadiiTokens(
                small = ((radius?.times(0.5f)) ?: ((control * 0.55f).coerceAtMost(7f) * scale)).dp,
                control = (radius ?: (control * scale)).dp,
                panel = panelRadius.dp,
                sheet = (panelRadius * 1.4f).dp,
                overlay = (panelRadius * 1.2f).dp,
                pill = radius?.dp ?: if (pill == 999) pill.dp else (pill * scale).dp,
            ),
            strokeWidth = width,
            focusWidth = maxOf(2.dp, width + 0.5.dp),
            elevationScale = if (intensity == null || hard) elevation else intensity / 5f,
            shadowOffset = if (intensity == null) offset.dp else offset.dp * (intensity / 5f),
            controlDurationMillis = if (reducedMotion) 1 else duration,
            overlayDurationMillis = if (reducedMotion) 1 else duration + 60,
            pressScale = if (reducedMotion) 1f else press,
            gapScale = gap,
            light = Color(light),
            shade = Color(shade),
            frosted = allowsTransparency && (frosted || surfaceStyle != SurfaceStyle.Minimal),
        )
    }

    return when (preset) {
        IqujiThemePreset.Iquji ->
            style(8, 12, 0xFFFFFFFF, 0xFF302732, elevation = 0.8f, gap = 0.95f, duration = 145)
        IqujiThemePreset.Linear ->
            style(6, 9, 0xFFFFFFFF, 0xFF252532, elevation = 0.28f, gap = 0.85f, duration = 125, pill = 6)
        IqujiThemePreset.Glassmorphism ->
            style(10, 15, 0xFFFFEFBC, 0xFF9A5827, stroke = 1f, frosted = true, duration = 185)
        IqujiThemePreset.LiquidGlass ->
            style(16, 20, 0xFFCCF9FF, 0xFF3171BF, stroke = 1.25f, elevation = 1.15f,
                duration = 210, press = 0.94f, frosted = true)
        IqujiThemePreset.Aurora ->
            style(12, 16, 0xFF44E1BE, 0xFFA277FF, duration = 220)
        IqujiThemePreset.Claymorphism ->
            style(14, 18, 0xFFFFF3D4, 0xFF8D507D, elevation = 1.3f, offset = 3, press = 0.94f, gap = 1.1f)
        IqujiThemePreset.Neumorphism ->
            style(10, 14, 0xFFFFFFFF, 0xFF304367, offset = 3, gap = 1.08f, duration = 195)
        IqujiThemePreset.Cyberpunk ->
            style(3, 5, 0xFF00EEF9, 0xFFFF258A, stroke = 1.25f, duration = 95, pill = 3)
        IqujiThemePreset.Pixel ->
            style(4, 6, 0xFFFFDA4B, 0xFF241344, stroke = 2f, elevation = 0f, offset = 3,
                duration = 65, press = 1f, pill = 4)
        IqujiThemePreset.Y2K ->
            style(14, 18, 0xFF90E6FF, 0xFFE67ADC, stroke = 1.25f, duration = 180)
        IqujiThemePreset.HandDrawn ->
            style(7, 12, 0xFFFFD47F, 0xFF553E2C, stroke = 1.5f, elevation = 0.2f, gap = 1.08f, pill = 8)
        IqujiThemePreset.DarkLuxury ->
            style(5, 9, 0xFFEFCB8C, 0xFF654223, elevation = 0.65f, gap = 1.12f, duration = 235, pill = 5)
        IqujiThemePreset.Bento ->
            style(10, 16, 0xFFD9F770, 0xFF5A7426, elevation = 0.4f, gap = 1.07f)
        IqujiThemePreset.NeoBrutalism ->
            style(4, 7, 0xFFFFD64B, 0xFF141418, stroke = 2.25f, elevation = 0f, offset = 4,
                duration = 90, press = 0.99f, pill = 4)
        IqujiThemePreset.Swiss ->
            style(0, 0, 0xFFF53B2F, 0xFF171719, stroke = 1f, elevation = 0f,
                gap = 1.1f, duration = 115, press = 1f, pill = 0)
        IqujiThemePreset.Editorial ->
            style(2, 3, 0xFFDFC995, 0xFF783822, elevation = 0.2f, gap = 1.14f, duration = 185, pill = 3)
    }
}
