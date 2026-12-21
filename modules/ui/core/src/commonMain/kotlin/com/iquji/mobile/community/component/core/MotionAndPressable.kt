package com.iquji.mobile.community.component.core

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import com.iquji.mobile.community.component.theme.IqujiThemeTokens
import com.iquji.mobile.community.component.theme.ThemeMotionSpecs

/** 响应全局 `ThemeConfig.reducedMotion` 偏好的统一动效规范读取器。 */
public object MotionDefaults {
    @Composable
    public fun <T> snappySpring(): FiniteAnimationSpec<T> =
        ThemeMotionSpecs.snappySpring(reducedMotion = IqujiThemeTokens.config.reducedMotion)

    @Composable
    public fun <T> indicatorSpring(): FiniteAnimationSpec<T> =
        ThemeMotionSpecs.indicatorSpring(reducedMotion = IqujiThemeTokens.config.reducedMotion)

    @Composable
    public fun <T> gentleSpring(): FiniteAnimationSpec<T> =
        if (IqujiThemeTokens.config.reducedMotion) controlTween() else ThemeMotionSpecs.gentleSpring()

    @Composable
    public fun <T> controlTween(): FiniteAnimationSpec<T> =
        ThemeMotionSpecs.controlTween(durationMillis = IqujiThemeTokens.style.controlDurationMillis)

    @Composable
    public fun <T> overlayTween(): FiniteAnimationSpec<T> =
        ThemeMotionSpecs.overlayTween(durationMillis = IqujiThemeTokens.style.overlayDurationMillis)
}

/** 无水波纹按压微缩修饰符；遵循 `reducedMotion` 设置并在禁用态保持静止。 */
@Composable
public fun Modifier.pressScale(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    targetScale: Float = 0.97f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val amount = (1f - IqujiThemeTokens.style.pressScale) / 0.03f
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) 1f - (1f - targetScale) * amount else 1f,
        animationSpec = MotionDefaults.snappySpring(),
        label = "pressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** 带无障碍角色、禁用判断且不附带 Material 水波纹的点击修饰符。 */
public fun Modifier.coreClickable(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    role: Role = Role.Button,
    onClickLabel: String? = null,
    onClick: () -> Unit,
): Modifier =
    clickable(
        interactionSource = interactionSource,
        indication = ControlIndication,
        enabled = enabled,
        onClickLabel = onClickLabel,
        role = role,
        onClick = onClick,
    )

/** 浮层与弹出面板首次进入组合时的淡入微缩出现动效。 */
@Composable
public fun AnimatedPresence(
    modifier: Modifier = Modifier,
    initialScale: Float = 0.95f,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(MotionDefaults.overlayTween()) + scaleIn(
            initialScale = initialScale,
            animationSpec = MotionDefaults.gentleSpring(),
        ),
        exit = fadeOut(MotionDefaults.controlTween()) + scaleOut(
            targetScale = initialScale,
            animationSpec = MotionDefaults.controlTween(),
        ),
    ) {
        content()
    }
}
