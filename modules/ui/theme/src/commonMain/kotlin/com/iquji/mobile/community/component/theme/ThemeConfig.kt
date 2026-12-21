package com.iquji.mobile.community.component.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.shape.CornerSmoothing
import com.iquji.mobile.community.component.shape.ShapeDefaults
import com.iquji.mobile.community.component.shape.ShapeTokens

/** 默认表面渲染风格：极简纯色细描边或半透明毛玻璃。 */
public enum class SurfaceStyle {
    /** 优先保持纯净中性表面，仅悬浮导航与弹窗使用毛玻璃。 */
    Minimal,

    /** 卡片与分组容器默认启用半透明毛玻璃材质。 */
    Frosted,
}

/** 全局毛玻璃材质及实时模糊偏好配置。 */
@Immutable
public data class GlassConfig(
    val enabled: Boolean = true,
    val defaultBlurRadius: Dp = 22.dp,
    val overlayBlurRadius: Dp = 28.dp,
    val hairlineWidth: Dp = 0.75.dp,
)

/**
 * 宿主应用外观全局配置对象。
 *
 * 将深浅外观、主题强调色、字体大小与排版风格、空间留白、平滑圆角曲率、玻璃材质与动效偏好
 * 集中建模为不可变配置，便于在运行时整体切换或持久化偏好。
 */
@Immutable
public data class ThemeConfig(
    val darkTheme: Boolean = false,
    val accentColor: Color? = null,
    val typography: TypographyConfig = TypographyConfig(),
    val spacingPreset: SpacingPreset = SpacingPreset.Standard,
    val cornerSmoothing: Float = CornerSmoothing.Standard.factor,
    val cornerScale: Float = 1f,
    val surfaceStyle: SurfaceStyle = SurfaceStyle.Minimal,
    val glass: GlassConfig = GlassConfig(),
    val reducedMotion: Boolean = false,
    val preset: IqujiThemePreset = IqujiThemePreset.Iquji,
)

/** 当前子树默认文本/图标前景色上下文（无 Material 依赖）。 */
public val LocalContentColor = compositionLocalOf { Color.Unspecified }

/** 当前子树继承文字样式上下文（无 Material 依赖）。 */
public val LocalTextStyle = compositionLocalOf(structuralEqualityPolicy()) { TextStyle.Default }

public val LocalThemeColors = staticCompositionLocalOf { ThemeColorDefaults.forPreset(IqujiThemePreset.Iquji, false) }
public val LocalThemeTypography = staticCompositionLocalOf { ThemeTypographyDefaults.build() }
public val LocalThemeShapes = staticCompositionLocalOf { ShapeDefaults.tokens() }
public val LocalThemeSpacing = staticCompositionLocalOf { SpacingTokens() }
public val LocalThemeStyle = staticCompositionLocalOf { ThemeConfig().styleTokens() }
public val LocalThemeConfig = staticCompositionLocalOf { ThemeConfig() }

/** 统一读取当前生效的色彩、排版、平滑形状、间距与全局外观配置。 */
public object IqujiThemeTokens {
    public val style: ThemeStyleTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeStyle.current

    public val colors: ThemeColors
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeColors.current

    public val typography: ThemeTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeTypography.current

    public val shapes: ShapeTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeShapes.current

    public val spacing: SpacingTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeSpacing.current

    public val config: ThemeConfig
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeConfig.current
}

/** 合并并向子树注入文本样式，继承未显式指定字段。 */
@Composable
public fun ProvideTextStyle(value: TextStyle, content: @Composable () -> Unit) {
    val merged = LocalTextStyle.current.merge(value)
    CompositionLocalProvider(LocalTextStyle provides merged, content = content)
}

/** 为主题根子树注入完整配置、色彩、平滑圆角、排版阶梯、间距与前景色上下文。 */
@Composable
public fun IqujiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    config: ThemeConfig = ThemeConfig(darkTheme = darkTheme),
    colors: ThemeColors? = null,
    content: @Composable () -> Unit,
) {
    val resolvedConfig = remember(darkTheme, config) {
        if (config.darkTheme == darkTheme) config else config.copy(darkTheme = darkTheme)
    }
    val preset = resolvedConfig.preset
    val resolvedColors = remember(preset, darkTheme, resolvedConfig.accentColor, colors) {
        colors ?: ThemeColorDefaults.forPreset(preset, darkTheme, resolvedConfig.accentColor)
    }
    val style = remember(resolvedConfig) { resolvedConfig.styleTokens() }
    val resolvedTypography = remember(preset, resolvedConfig.typography) {
        resolvedConfig.presetTypography()
    }
    val resolvedShapes = remember(style, resolvedConfig.cornerSmoothing, resolvedConfig.cornerScale) {
        resolvedConfig.presetShapes(style)
    }
    val resolvedSpacing = remember(style.gapScale, resolvedConfig.spacingPreset) {
        resolvedConfig.presetSpacing(style)
    }

    CompositionLocalProvider(
        LocalThemeConfig provides resolvedConfig,
        LocalThemeStyle provides style,
        LocalThemeColors provides resolvedColors,
        LocalThemeTypography provides resolvedTypography,
        LocalThemeShapes provides resolvedShapes,
        LocalThemeSpacing provides resolvedSpacing,
        LocalContentColor provides resolvedColors.ink,
        LocalTextStyle provides resolvedTypography.bodyLarge,
        content = content,
    )
}
