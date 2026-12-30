package com.iquji.mobile.community.component.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 全局空间留白密度预设。 */
public enum class SpacingPreset(public val factor: Float) {
    Compact(0.85f),
    Standard(1.00f),
    Relaxed(1.18f),
}

/** 控件间距系统令牌，独立于触控最小尺寸与描边厚度。 */
@Immutable
public data class SpacingTokens(
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 16.dp,
    val extraLarge: Dp = 24.dp,
) {
    internal fun scaled(factor: Float): SpacingTokens = if (factor == 1f) this else SpacingTokens(
        extraSmall = extraSmall * factor,
        small = small * factor,
        medium = medium * factor,
        large = large * factor,
        extraLarge = extraLarge * factor,
    )
}

/** 间距阶梯工厂。 */
public object SpacingDefaults {
    public fun tokens(preset: SpacingPreset = SpacingPreset.Standard): SpacingTokens = SpacingTokens().scaled(preset.factor)
}

/** 极简顺滑微动效曲线与弹簧参数，支持减弱动效偏好（reducedMotion）。 */
public object ThemeMotionSpecs {
    private val StandardEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

    public fun <T> snappySpring(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) {
            tween(durationMillis = 1)
        } else {
            spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
        }

    public fun <T> gentleSpring(reducedMotion: Boolean = false): SpringSpec<T> =
        if (reducedMotion) {
            spring(dampingRatio = 1f, stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
        }

    public fun <T> indicatorSpring(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) {
            tween(durationMillis = 1)
        } else {
            spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
        }

    public fun <T> controlTween(
        durationMillis: Int = 180,
        reducedMotion: Boolean = false,
    ): TweenSpec<T> = tween(
        durationMillis = if (reducedMotion) 1 else durationMillis,
        easing = StandardEasing,
    )

    public fun <T> overlayTween(
        durationMillis: Int = 240,
        reducedMotion: Boolean = false,
    ): TweenSpec<T> = tween(
        durationMillis = if (reducedMotion) 1 else durationMillis,
        easing = FastOutSlowInEasing,
    )
}
