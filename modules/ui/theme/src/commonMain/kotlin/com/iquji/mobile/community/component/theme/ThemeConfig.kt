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

/** 独立于配色和圆角的表面材质。关闭 [GlassConfig.enabled] 时始终使用不透明表面。 */
public enum class SurfaceStyle {
    /** 沿用预设材质。默认风格的卡片使用实色，悬浮导航与弹窗使用玻璃。 */
    Minimal,

    /** 卡片与分组容器默认启用半透明毛玻璃材质。 */
    Frosted,

    /** 实色表面，无背景模糊和材质高光。 */
    Solid,

    /** 玻璃表面，保留更多背景颜色和边缘高光。 */
    Glass,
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
    /** 控件基准圆角，范围 0–24 dp。指定时优先于预设和 cornerScale，面板等按比例派生。 */
    val cornerRadius: Dp? = null,
    /** 阴影强度 0–10，0 关闭投影，null 沿用预设。 */
    val shadowIntensity: Int? = null,
) {
    /** 宿主可在系统要求减少透明度时关闭 glass.enabled，同时禁用模糊和半透明填色。 */
    public val allowsTransparency: Boolean get() = glass.enabled && surfaceStyle != SurfaceStyle.Solid
}

/** 系统偏好只收紧动效和材质，保留宿主配置，便于偏好切换后恢复。 */
internal data class SystemAppearance(
    val reducedMotion: Boolean,
    val reducedTransparency: Boolean = false,
) {
    fun applyTo(config: ThemeConfig, dark: Boolean): ThemeConfig = config.copy(
        darkTheme = dark,
        reducedMotion = reducedMotion || config.reducedMotion,
        glass = if (reducedTransparency && config.glass.enabled) config.glass.copy(enabled = false) else config.glass,
    )
}

@Composable
internal expect fun systemAppearance(): SystemAppearance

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
    val system = systemAppearance()
    val resolvedConfig = remember(darkTheme, config, system) {
        system.applyTo(config, darkTheme)
    }
    val preset = resolvedConfig.preset
    val palette = remember(preset, darkTheme, resolvedConfig.accentColor, colors) {
        colors ?: ThemeColorDefaults.forPreset(preset, darkTheme, resolvedConfig.accentColor)
    }
    val resolvedColors = remember(palette, resolvedConfig.surfaceStyle, resolvedConfig.allowsTransparency) {
        resolvedConfig.surfaceColors(palette)
    }
    val style = remember(resolvedConfig) { resolvedConfig.styleTokens() }
    val resolvedTypography = remember(preset, resolvedConfig.typography) {
        resolvedConfig.presetTypography()
    }
    val resolvedShapes = remember(style.radii, preset, resolvedConfig.cornerSmoothing) {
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
