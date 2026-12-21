package com.iquji.mobile.community.component.theme

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.shape.ShapeDefaults
import com.iquji.mobile.community.component.shape.ShapeTokens
import com.iquji.mobile.community.component.shape.SmoothRoundedCornerShape

internal fun ThemeConfig.presetSpacing(style: ThemeStyleTokens): SpacingTokens {
    val spacing = SpacingDefaults.tokens(spacingPreset)
    return spacing.copy(
        extraSmall = spacing.extraSmall * style.gapScale,
        small = spacing.small * style.gapScale,
        medium = spacing.medium * style.gapScale,
        large = spacing.large * style.gapScale,
        extraLarge = spacing.extraLarge * style.gapScale,
    )
}

internal fun ThemeConfig.presetTypography(): ThemeTypography {
    val style = when (preset) {
        IqujiThemePreset.Editorial, IqujiThemePreset.DarkLuxury, IqujiThemePreset.HandDrawn ->
            TypographyStylePreset.Editorial
        IqujiThemePreset.Linear, IqujiThemePreset.Cyberpunk, IqujiThemePreset.Swiss ->
            TypographyStylePreset.Compact
        else -> TypographyStylePreset.Standard
    }
    val base = ThemeTypographyDefaults.build(
        if (typography.stylePreset == TypographyStylePreset.Standard) typography.copy(stylePreset = style) else typography,
    )
    // 宿主指定的字体优先，保证自带字库的环境可以显示所有本地化字形。
    val family = if (typography.fontFamily != FontFamily.Default) typography.fontFamily else when (preset) {
        IqujiThemePreset.Editorial, IqujiThemePreset.DarkLuxury, IqujiThemePreset.HandDrawn -> FontFamily.Serif
        IqujiThemePreset.Pixel, IqujiThemePreset.Cyberpunk -> FontFamily.Monospace
        else -> FontFamily.Default
    }
    fun TextStyle.heading(): TextStyle = copy(
        fontFamily = family,
        fontWeight = when (preset) {
            IqujiThemePreset.DarkLuxury -> FontWeight.Medium
            IqujiThemePreset.NeoBrutalism, IqujiThemePreset.Swiss -> FontWeight.Black
            IqujiThemePreset.Pixel, IqujiThemePreset.Y2K, IqujiThemePreset.Claymorphism -> FontWeight.Bold
            else -> fontWeight
        },
    )
    return base.copy(
        displayLarge = base.displayLarge.heading(),
        displayMedium = base.displayMedium.heading(),
        displaySmall = base.displaySmall.heading(),
        headlineLarge = base.headlineLarge.heading(),
        headlineMedium = base.headlineMedium.heading(),
        headlineSmall = base.headlineSmall.heading(),
        titleLarge = base.titleLarge.heading(),
        titleMedium = base.titleMedium.heading(),
        titleSmall = base.titleSmall.heading(),
        labelLarge = base.labelLarge.heading(),
    )
}

internal fun ThemeConfig.presetShapes(style: ThemeStyleTokens): ShapeTokens {
    val base = ShapeDefaults.tokens(cornerSmoothing, cornerScale, style.radii)
    fun create(radius: Dp): Shape = when (preset) {
        IqujiThemePreset.Pixel, IqujiThemePreset.Cyberpunk, IqujiThemePreset.HandDrawn ->
            CutOutline(radius, preset)
        else -> SmoothRoundedCornerShape(radius, cornerSmoothing)
    }
    val pill = if (base.radii.pill == 999.dp) base.pill else create(base.radii.pill * cornerScale.coerceAtLeast(0f))
    return when (preset) {
        IqujiThemePreset.Pixel, IqujiThemePreset.Cyberpunk, IqujiThemePreset.HandDrawn -> base.copy(
            small = create(base.radii.small),
            control = create(base.radii.control),
            panel = create(base.radii.panel),
            sheet = create(base.radii.sheet),
            overlay = create(base.radii.overlay),
            pill = pill,
        )
        else -> base.copy(pill = pill)
    }
}

private data class CutOutline(val radius: Dp, val preset: IqujiThemePreset) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val r = minOf(with(density) { radius.toPx() }, size.minDimension * 0.25f)
        if (r <= 0f) return Outline.Rectangle(Rect(0f, 0f, w, h))
        val p = Path()
        when (preset) {
            IqujiThemePreset.Pixel -> with(p) {
                val u = r / 2f
                moveTo(r, 0f)
                lineTo(w - r, 0f)
                lineTo(w - r, u)
                lineTo(w - u, u)
                lineTo(w - u, r)
                lineTo(w, r)
                lineTo(w, h - r)
                lineTo(w - u, h - r)
                lineTo(w - u, h - u)
                lineTo(w - r, h - u)
                lineTo(w - r, h)
                lineTo(r, h)
                lineTo(r, h - u)
                lineTo(u, h - u)
                lineTo(u, h - r)
                lineTo(0f, h - r)
                lineTo(0f, r)
                lineTo(u, r)
                lineTo(u, u)
                lineTo(r, u)
            }
            IqujiThemePreset.Cyberpunk -> with(p) {
                moveTo(r * 2f, 0f)
                lineTo(w, 0f)
                lineTo(w, h - r * 2f)
                lineTo(w - r * 2f, h)
                lineTo(0f, h)
                lineTo(0f, r * 2f)
            }
            else -> with(p) {
                // 固定手绘轮廓，重组和滚动不会引入随机抖动。
                val wobble = r * 0.18f
                moveTo(r, wobble)
                cubicTo(w * 0.32f, 0f, w * 0.78f, wobble * 2f, w - r, 0f)
                cubicTo(w, 0f, w, wobble, w - wobble, r)
                cubicTo(w - wobble, h * 0.28f, w, h * 0.72f, w, h - r)
                cubicTo(w, h, w - wobble, h, w - r, h - wobble)
                cubicTo(w * 0.8f, h, w * 0.45f, h - wobble, r, h)
                cubicTo(0f, h, 0f, h - wobble, wobble, h - r)
                cubicTo(wobble, h * 0.65f, 0f, h * 0.35f, 0f, r)
                cubicTo(0f, wobble, wobble, 0f, r, wobble)
            }
        }
        p.close()
        return Outline.Generic(p)
    }
}
