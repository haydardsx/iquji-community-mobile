package com.iquji.mobile.community.component.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.blur.LocalBackdrop
import com.iquji.mobile.community.component.blur.backdropBlur
import com.iquji.mobile.community.component.theme.IqujiThemeTokens

/**
 * 液态毛玻璃表面材质描述符。
 *
 * 将模糊半径、半透明底色、顶部高光渐变、细描边与柔和投影收敛为单一配置对象，
 * 既可通过 [GlassDefaults] 取用语义预设，也可按页面层次精细微调。
 */
@Immutable
public data class GlassStyle(
    val shape: Shape? = null,
    val blurRadius: Dp = 22.dp,
    val tintColor: Color = Color.Unspecified,
    val elevated: Boolean = false,
    val shadowLevel: ShadowLevel = ShadowLevel.None,
    val hairlineWidth: Dp = Dp.Unspecified,
    val hairlineColor: Color = Color.Unspecified,
    val highlightColor: Color = Color.Unspecified,
)

/** 各材质层次预设工厂。 */
public object GlassDefaults {
    /** 常规半透明玻璃面板样式，适用于信息卡片与悬浮工具栏。 */
    @Composable
    public fun surface(
        shape: Shape? = null,
        blurRadius: Dp = IqujiThemeTokens.config.glass.defaultBlurRadius,
        tintColor: Color = Color.Unspecified,
        elevated: Boolean = false,
        shadowLevel: ShadowLevel = ShadowLevel.None,
    ): GlassStyle =
        GlassStyle(
            shape = shape,
            blurRadius = blurRadius,
            tintColor = tintColor,
            elevated = elevated,
            shadowLevel = shadowLevel,
        )

    /** 顶层玻璃浮层样式，适用于弹窗、确认框、底部抽屉与气泡。 */
    @Composable
    public fun overlay(
        shape: Shape = IqujiThemeTokens.shapes.overlay,
        blurRadius: Dp = IqujiThemeTokens.config.glass.overlayBlurRadius,
        tintColor: Color = IqujiThemeTokens.colors.glassOverlay,
        shadowLevel: ShadowLevel = ShadowLevel.Floating,
    ): GlassStyle =
        GlassStyle(
            shape = shape,
            blurRadius = blurRadius,
            tintColor = tintColor,
            elevated = true,
            shadowLevel = shadowLevel,
        )

    /** 浮动胶囊导航栏样式，强调通透半透明与顶部高光光泽。 */
    @Composable
    public fun floatingBar(
        shape: Shape = IqujiThemeTokens.shapes.pill,
        blurRadius: Dp = IqujiThemeTokens.config.glass.overlayBlurRadius,
        tintColor: Color = IqujiThemeTokens.colors.glassElevated,
        shadowLevel: ShadowLevel = ShadowLevel.Raised,
    ): GlassStyle =
        GlassStyle(
            shape = shape,
            blurRadius = blurRadius,
            tintColor = tintColor,
            elevated = true,
            shadowLevel = shadowLevel,
        )
}

/** 计算在实时背景模糊启用与降级（无背景源或关闭模糊）时的实际渲染底色。 */
internal fun resolvedGlassTint(
    baseTint: Color,
    isDark: Boolean,
    blurActive: Boolean,
): Color {
    if (blurActive) return baseTint
    val fallbackAlpha = if (isDark) {
        maxOf(baseTint.alpha, 0.88f)
    } else {
        maxOf(baseTint.alpha, 0.90f)
    }
    return baseTint.copy(alpha = fallbackAlpha)
}

/**
 * 兼具背景实时高斯模糊、半透明色罩、顶部光泽渐变与极细内描边的通用玻璃容器。
 *
 * 未挂接背景录制时增加填色不透明度。全局禁用透明度时完全关闭采样、透色和边缘高光。
 */
@Composable
public fun GlassSurface(
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassDefaults.surface(),
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = IqujiThemeTokens.colors
    val config = IqujiThemeTokens.config
    val shapes = IqujiThemeTokens.shapes
    val finish = Modifier.surfaceFinish()

    val resolvedShape = style.shape ?: shapes.panel
    val backdrop = LocalBackdrop.current
    val blurEnabled = config.allowsTransparency && backdrop != null && style.blurRadius > 0.dp
    val baseTint = when {
        style.tintColor != Color.Unspecified -> style.tintColor
        style.elevated -> colors.glassElevated
        else -> colors.glassSurface
    }
    val effectiveTint = if (config.allowsTransparency) {
        resolvedGlassTint(baseTint, isDark = colors.isDark, blurActive = blurEnabled)
    } else {
        baseTint.compositeOver(colors.surface.copy(alpha = 1f))
    }
    val resolvedHairlineWidth =
        if (style.hairlineWidth != Dp.Unspecified) style.hairlineWidth else IqujiThemeTokens.style.strokeWidth
    val resolvedHairlineColor = when {
        style.hairlineColor != Color.Unspecified -> style.hairlineColor
        style.elevated -> colors.hairlineStrong
        else -> colors.hairline
    }
    val resolvedHighlight = when {
        !config.allowsTransparency -> Color.Transparent
        style.highlightColor != Color.Unspecified -> style.highlightColor
        else -> colors.glassEdgeHighlight
    }

    Box(
        modifier = modifier
            .softShadow(style.shadowLevel, resolvedShape)
            .clip(resolvedShape)
            .then(if (blurEnabled) Modifier else Modifier.background(effectiveTint, resolvedShape).then(finish))
            .drawBehind {
                // 高光层必须绘制在容器背景而非前景内容之后，避免浅色主题下泛白遮盖顶栏文字。
                if (!blurEnabled && resolvedHighlight.alpha > 0f && size.height > 0f) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(resolvedHighlight.copy(alpha = resolvedHighlight.alpha * 0.45f), Color.Transparent),
                            startY = 0f,
                            endY = size.height * 0.45f,
                        ),
                        topLeft = Offset.Zero,
                        size = Size(size.width, size.height * 0.45f),
                    )
                }
            }
            .border(resolvedHairlineWidth, resolvedHairlineColor, resolvedShape),
    ) {
        if (blurEnabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .backdropBlur(
                        state = backdrop,
                        blurRadius = style.blurRadius,
                        shape = resolvedShape,
                    )
                    .background(effectiveTint, resolvedShape)
                    .then(finish)
                    .drawBehind {
                        if (resolvedHighlight.alpha > 0f && size.height > 0f) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(resolvedHighlight.copy(alpha = resolvedHighlight.alpha * 0.45f), Color.Transparent),
                                    startY = 0f,
                                    endY = size.height * 0.45f,
                                ),
                                topLeft = Offset.Zero,
                                size = Size(size.width, size.height * 0.45f),
                            )
                        }
                    },
            )
        }
        content()
    }
}
