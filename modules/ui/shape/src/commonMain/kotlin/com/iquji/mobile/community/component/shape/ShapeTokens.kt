package com.iquji.mobile.community.component.shape

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 组件系统统一圆角尺寸令牌（Dp 刻度），便于配合主题缩放或单独读取。 */
@Immutable
public data class CornerRadiiTokens(
    val small: Dp = 8.dp,
    val control: Dp = 12.dp,
    val panel: Dp = 18.dp,
    val sheet: Dp = 26.dp,
    val overlay: Dp = 22.dp,
    val pill: Dp = 999.dp,
)

/** 依据圆角尺寸与平滑因子派生的形状集合，支持组件全局连续曲率统一。 */
@Immutable
public data class ShapeTokens(
    val small: Shape,
    val control: Shape,
    val panel: Shape,
    val sheet: Shape,
    val overlay: Shape,
    val pill: Shape,
    val radii: CornerRadiiTokens,
)

/** 形状系统默认工厂，支持调整整体平滑度与缩放倍率。 */
public object ShapeDefaults {
    public fun tokens(
        smoothing: Float = CornerSmoothing.Standard.factor,
        scale: Float = 1f,
        radii: CornerRadiiTokens = CornerRadiiTokens(),
    ): ShapeTokens {
        val factor = scale.coerceAtLeast(0f)
        val scaledRadii = CornerRadiiTokens(
            small = radii.small * factor,
            control = radii.control * factor,
            panel = radii.panel * factor,
            sheet = radii.sheet * factor,
            overlay = radii.overlay * factor,
            pill = radii.pill,
        )
        return ShapeTokens(
            small = SmoothRoundedCornerShape(scaledRadii.small, smoothing),
            control = SmoothRoundedCornerShape(scaledRadii.control, smoothing),
            panel = SmoothRoundedCornerShape(scaledRadii.panel, smoothing),
            sheet = SmoothRoundedCornerShape(scaledRadii.sheet, smoothing),
            overlay = SmoothRoundedCornerShape(scaledRadii.overlay, smoothing),
            pill = PillSmoothShape,
            radii = scaledRadii,
        )
    }
}
