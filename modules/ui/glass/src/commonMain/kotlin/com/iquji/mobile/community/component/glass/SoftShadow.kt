package com.iquji.mobile.community.component.glass

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import com.iquji.mobile.community.component.theme.IqujiThemePreset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.theme.IqujiThemeTokens

/** 轻量柔和投影层级：克制弥散，避免厚重黑影遮盖界面留白。 */
public enum class ShadowLevel {
    /** 无投影，适用于贴合底板的扁平或极简元素。 */
    None,

    /** 轻微浮起，适用于按钮、胶囊选中项及列表分组。 */
    Subtle,

    /** 卡片与信息面板抬升，适用于主卡与浮层标题栏。 */
    Raised,

    /** 顶层浮动容器，适用于悬浮底栏、弹窗与动作抽屉。 */
    Floating,
}

/** 投影物理高度与明暗双色不透明度描述。 */
@Immutable
public data class ShadowSpec(
    val elevation: Dp,
    val lightSpotAlpha: Float,
    val lightAmbientAlpha: Float,
    val darkSpotAlpha: Float,
    val darkAmbientAlpha: Float,
)

/** 各级投影默认参数表。 */
public object ShadowDefaults {
    public val None: ShadowSpec = ShadowSpec(0.dp, 0f, 0f, 0f, 0f)
    public val Subtle: ShadowSpec = ShadowSpec(4.dp, 0.05f, 0.03f, 0.22f, 0.14f)
    public val Raised: ShadowSpec = ShadowSpec(10.dp, 0.07f, 0.04f, 0.30f, 0.20f)
    public val Floating: ShadowSpec = ShadowSpec(18.dp, 0.10f, 0.06f, 0.38f, 0.26f)

    /** 按层级读取投影规格。 */
    public fun spec(level: ShadowLevel): ShadowSpec =
        when (level) {
            ShadowLevel.None -> None
            ShadowLevel.Subtle -> Subtle
            ShadowLevel.Raised -> Raised
            ShadowLevel.Floating -> Floating
        }
}

/** 计算深浅模式下主阴影与环境阴影透明度组合。 */
internal fun resolvedShadowAlpha(isDark: Boolean, level: ShadowLevel): Pair<Float, Float> {
    val spec = ShadowDefaults.spec(level)
    return if (isDark) {
        spec.darkSpotAlpha to spec.darkAmbientAlpha
    } else {
        spec.lightSpotAlpha to spec.lightAmbientAlpha
    }
}

/** 根据当前主题明暗状态为任意平滑形状附加柔和弥散阴影。 */
@Composable
public fun Modifier.softShadow(
    level: ShadowLevel,
    shape: Shape = CircleShape,
): Modifier {
    if (level == ShadowLevel.None) return this
    val spec = ShadowDefaults.spec(level)
    val colors = IqujiThemeTokens.colors
    val isDark = colors.isDark
    val style = IqujiThemeTokens.style
    val (spotAlpha, ambientAlpha) = resolvedShadowAlpha(isDark, level)
    // 以同一轮廓绘制环境光和下偏主影，避免平台默认 elevation 对半透明阴影再次衰减。
    val depth = spec.elevation * style.elevationScale
    val strength = style.elevationScale.coerceAtMost(1.6f)
    val tint = if (isDark) Color.Black else style.shade
    val elevated = if (depth == 0.dp) this else dropShadow(
        shape = shape,
        shadow = Shadow(
            radius = depth * 0.42f,
            color = tint.copy(alpha = ambientAlpha * strength),
            offset = DpOffset(0.dp, depth * 0.12f),
        ),
    ).dropShadow(
        shape = shape,
        shadow = Shadow(
            radius = depth * 0.95f,
            color = tint.copy(alpha = spotAlpha * strength),
            offset = DpOffset(0.dp, depth * 0.38f),
        ),
    )
    if (style.shadowOffset == 0.dp) return elevated
    val hard = style.preset == IqujiThemePreset.Pixel || style.preset == IqujiThemePreset.NeoBrutalism
    val scale = if (level == ShadowLevel.Subtle) 0.65f else 1f
    return elevated.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val shift = style.shadowOffset.toPx() * scale
        val highlight = style.light.copy(alpha = if (isDark) 0.08f else 0.8f)
        val shade = if (isDark) Color.Black.copy(alpha = 0.5f) else style.shade.copy(alpha = 0.22f)
        onDrawBehind {
            if (hard) {
                translate(shift, shift) { drawOutline(outline, colors.ink) }
            } else {
                // 叠加数层低透明度轮廓，低端设备也能保留双向受光层次。
                for (i in 1..4) {
                    val amount = shift * (i / 4f)
                    translate(-amount, -amount) { drawOutline(outline, highlight, alpha = 0.25f) }
                    translate(amount, amount) { drawOutline(outline, shade, alpha = 0.25f) }
                }
            }
        }
    }
}
