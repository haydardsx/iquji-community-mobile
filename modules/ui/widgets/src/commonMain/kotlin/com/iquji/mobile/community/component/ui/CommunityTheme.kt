package com.iquji.mobile.community.component.ui

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.iquji.mobile.community.component.blur.BackdropState
import com.iquji.mobile.community.component.blur.LocalBackdrop
import com.iquji.mobile.community.component.blur.backdropSource
import com.iquji.mobile.community.component.blur.rememberBackdropState
import com.iquji.mobile.community.component.core.CoreText
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.NoticeData
import com.iquji.mobile.community.component.core.NoticeDuration
import com.iquji.mobile.community.component.core.NoticeDismissResult
import com.iquji.mobile.community.component.core.NoticeHostState
import com.iquji.mobile.community.component.core.rememberNoticeHostState
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface
import com.iquji.mobile.community.component.glass.ShadowLevel
import com.iquji.mobile.community.component.glass.softShadow
import com.iquji.mobile.community.component.shape.CornerRadiiTokens
import com.iquji.mobile.community.component.shape.CornerSmoothing
import com.iquji.mobile.community.component.theme.IqujiThemeTokens as ThemeTokens
import com.iquji.mobile.community.component.theme.LocalContentColor
import com.iquji.mobile.community.component.theme.LocalTextStyle
import com.iquji.mobile.community.component.theme.LocalThemeSpacing
import com.iquji.mobile.community.component.theme.SpacingPreset
import com.iquji.mobile.community.component.theme.SpacingTokens
import com.iquji.mobile.community.component.theme.SurfaceStyle
import com.iquji.mobile.community.component.theme.TextSizePreset
import com.iquji.mobile.community.component.theme.ThemeColorDefaults
import com.iquji.mobile.community.component.theme.ThemeColors
import com.iquji.mobile.community.component.theme.ThemeConfig
import com.iquji.mobile.community.component.theme.ThemeStyleTokens
import com.iquji.mobile.community.component.theme.ThemeTypography
import com.iquji.mobile.community.component.theme.TypographyConfig
import com.iquji.mobile.community.component.theme.TypographyStylePreset

public typealias IqujiColors = ThemeColors
public typealias IqujiRadii = CornerRadiiTokens
public typealias IqujiSpacing = SpacingTokens
public typealias IqujiTypography = ThemeTypography
public typealias IqujiThemeConfig = ThemeConfig
public typealias IqujiTextSizePreset = TextSizePreset
public typealias IqujiTypographyStylePreset = TypographyStylePreset
public typealias IqujiSpacingPreset = SpacingPreset
public typealias IqujiSurfaceStyle = SurfaceStyle
public typealias IqujiCornerSmoothing = CornerSmoothing
public typealias IqujiBackdropState = BackdropState
public typealias IqujiShadowLevel = ShadowLevel
public typealias IqujiSnackbarState = NoticeHostState
public typealias IqujiSnackbarData = NoticeData
public typealias IqujiSnackbarDuration = NoticeDuration
public typealias IqujiSnackbarResult = NoticeDismissResult

/** 组件库当前语义前景色上下文（无 Material 依赖）。 */
public val IqujiLocalContentColor = LocalContentColor

/** 组件库当前继承文本样式上下文（无 Material 依赖）。 */
public val IqujiLocalTextStyle = LocalTextStyle

/** 组件库当前间距阶梯上下文。 */
public val IqujiLocalSpacing = LocalThemeSpacing

/** 组件库实时背景采样器上下文；浮层与窗口弹层应置空。 */
public val IqujiLocalBackdrop = LocalBackdrop

/** 组件库动效规格读取器（自动响应全局 reducedMotion 配置）。 */
internal typealias IqujiMotionSpecs = MotionDefaults

/** 统一访问组件库当前颜色、排版、平滑形状、间距与全局主题配置。 */
public object IqujiThemeTokens {
    public val style: ThemeStyleTokens
        @Composable
        @ReadOnlyComposable
        get() = ThemeTokens.style

    public val colors: IqujiColors
        @Composable
        @ReadOnlyComposable
        get() = ThemeTokens.colors

    public val typography: IqujiTypography
        @Composable
        @ReadOnlyComposable
        get() = ThemeTokens.typography

    public val shapes
        @Composable
        @ReadOnlyComposable
        get() = ThemeTokens.shapes

    public val radii: IqujiRadii
        @Composable
        @ReadOnlyComposable
        get() = ThemeTokens.shapes.radii

    public val spacing: IqujiSpacing
        @Composable
        @ReadOnlyComposable
        get() = ThemeTokens.spacing

    public val config: IqujiThemeConfig
        @Composable
        @ReadOnlyComposable
        get() = ThemeTokens.config
}

/** 创建并记住页面背景采样源状态，配合 [Modifier.iqujiBackdropSource] 使用。 */
@Composable
public fun rememberIqujiBackdropState(): IqujiBackdropState = rememberBackdropState()

/** 标记页面下层可被玻璃控件与悬浮导航栏实时模糊采样的内容区域。 */
public fun Modifier.iqujiBackdropSource(state: IqujiBackdropState): Modifier = backdropSource(state)

/** 创建并记住零 Material 依赖的轻提示队列控制器。 */
@Composable
public fun rememberIqujiSnackbarState(): IqujiSnackbarState = rememberNoticeHostState()

/** 按当前主题与圆角形状附加柔和轻投影。 */
@Composable
public fun Modifier.iqujiSoftShadow(
    level: IqujiShadowLevel,
    shape: Shape = RoundedCornerShape(IqujiThemeTokens.radii.panel),
): Modifier = softShadow(level, shape)

/**
 * 轻量文本展示组件（零 Material 依赖，自动继承 [IqujiLocalContentColor] 与 [IqujiLocalTextStyle]）。
 */
@Composable
public fun IqujiText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current,
) {
    CoreText(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style,
    )
}

/**
 * 极简液态毛玻璃容器，整合实时高斯模糊、半透明色罩、顶部光泽渐变与细内描边。
 */
@Composable
public fun IqujiGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = IqujiThemeTokens.shapes.panel,
    blurRadius: Dp = IqujiThemeTokens.config.glass.defaultBlurRadius,
    tintColor: Color = Color.Unspecified,
    elevated: Boolean = false,
    shadowLevel: IqujiShadowLevel = IqujiShadowLevel.None,
    content: @Composable BoxScope.() -> Unit,
) {
    GlassSurface(
        modifier = modifier,
        style = GlassDefaults.surface(
            shape = shape,
            blurRadius = blurRadius,
            tintColor = tintColor,
            elevated = elevated,
            shadowLevel = shadowLevel,
        ),
        content = content,
    )
}

/**
 * 根据配置提供当前子树的预设、颜色、尺寸、材质与交互令牌。
 */
@Composable
public fun IqujiTheme(
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme(),
    config: ThemeConfig = ThemeConfig(darkTheme = darkTheme),
    colors: IqujiColors? = null,
    content: @Composable () -> Unit,
) {
    com.iquji.mobile.community.component.theme.IqujiTheme(
        darkTheme = darkTheme,
        config = config,
        colors = colors,
        content = content,
    )
}

/** 按单品牌强调色、字体阶梯、风格与平滑圆角快速配置极简主题。 */
@Composable
public fun IqujiTheme(
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme(),
    accentColor: Color,
    fontFamily: FontFamily = FontFamily.Default,
    textSize: TextSizePreset = TextSizePreset.Standard,
    typographyStyle: TypographyStylePreset = TypographyStylePreset.Standard,
    spacingPreset: SpacingPreset = SpacingPreset.Standard,
    surfaceStyle: SurfaceStyle = SurfaceStyle.Minimal,
    cornerSmoothing: Float = CornerSmoothing.Standard.factor,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val config = ThemeConfig(
        darkTheme = darkTheme,
        accentColor = accentColor,
        typography = TypographyConfig(
            fontFamily = fontFamily,
            sizePreset = textSize,
            stylePreset = typographyStyle,
        ),
        spacingPreset = spacingPreset,
        cornerSmoothing = cornerSmoothing,
        surfaceStyle = surfaceStyle,
        reducedMotion = reducedMotion,
    )
    IqujiTheme(
        darkTheme = darkTheme,
        config = config,
        colors = ThemeColorDefaults.derive(accent = accentColor, isDark = darkTheme),
        content = content,
    )
}
