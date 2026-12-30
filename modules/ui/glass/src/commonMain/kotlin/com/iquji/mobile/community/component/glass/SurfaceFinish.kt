package com.iquji.mobile.community.component.glass

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.iquji.mobile.community.component.theme.IqujiThemePreset
import com.iquji.mobile.community.component.theme.IqujiThemeTokens
import com.iquji.mobile.community.component.theme.SurfaceStyle

/**
 * 在表面底色与内容之间叠加预设材质。调用前先裁切到实际形状。
 * 实心按钮限制高光强度，文字和图标不参与混色。
 */
@Composable
public fun Modifier.surfaceFinish(solidAction: Boolean = false): Modifier {
    val config = IqujiThemeTokens.config
    if (!config.allowsTransparency || (solidAction && config.accentColor != null)) return this
    val style = IqujiThemeTokens.style
    val dark = IqujiThemeTokens.colors.isDark
    if (config.surfaceStyle == SurfaceStyle.Minimal) when (style.preset) {
        IqujiThemePreset.Linear, IqujiThemePreset.Swiss, IqujiThemePreset.Editorial,
        IqujiThemePreset.NeoBrutalism, IqujiThemePreset.Pixel, IqujiThemePreset.HandDrawn -> return this
        else -> Unit
    }
    return drawWithCache {
        // 暗色高光会与玻璃顶部的光泽叠加，须在预设色板的对比度余量内。
        val high = if (solidAction) 0.055f else if (dark) 0.035f else 0.08f
        val low = if (solidAction) 0.05f else if (dark) 0.05f else 0.06f
        val clear = Color.Transparent
        val glow = style.light.copy(alpha = high)
        val shade = style.shade.copy(alpha = low)
        val sheen = when (config.surfaceStyle) {
            SurfaceStyle.Glass -> Brush.linearGradient(
                0f to Color.White.copy(alpha = high),
                0.30f to clear,
                0.78f to shade,
                1f to glow,
            )
            SurfaceStyle.Frosted -> Brush.verticalGradient(0f to glow, 0.45f to clear, 1f to shade)
            else -> when (style.preset) {
                IqujiThemePreset.LiquidGlass -> Brush.verticalGradient(
                    0f to Color.White.copy(alpha = high * 1.6f),
                    0.15f to glow,
                    0.48f to clear,
                    0.91f to shade,
                    1f to glow,
                )
                IqujiThemePreset.Aurora -> Brush.linearGradient(listOf(glow, clear, shade), end = Offset(size.width, size.height))
                IqujiThemePreset.Cyberpunk -> Brush.horizontalGradient(listOf(glow, clear, shade))
                IqujiThemePreset.Y2K -> Brush.linearGradient(
                    0f to glow, 0.32f to shade, 0.48f to Color.White.copy(alpha = high), 0.57f to clear, 1f to glow,
                )
                IqujiThemePreset.Claymorphism, IqujiThemePreset.Neumorphism ->
                    Brush.verticalGradient(0f to glow, 0.22f to clear, 0.78f to clear, 1f to shade)
                IqujiThemePreset.DarkLuxury ->
                    Brush.linearGradient(0f to shade, 0.55f to clear, 1f to glow)
                IqujiThemePreset.Bento -> Brush.horizontalGradient(listOf(glow, clear))
                else -> Brush.verticalGradient(0f to glow, 0.33f to clear, 1f to clear)
            }
        }
        onDrawBehind { if (size.minDimension > 0f) drawRect(sheen) }
    }
}
