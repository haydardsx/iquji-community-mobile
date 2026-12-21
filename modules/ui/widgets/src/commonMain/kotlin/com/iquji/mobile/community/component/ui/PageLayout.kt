package com.iquji.mobile.community.component.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.blur.BackdropHost
import com.iquji.mobile.community.component.blur.LocalBackdrop
import com.iquji.mobile.community.component.blur.LocalModalBlur
import com.iquji.mobile.community.component.blur.backdropSource
import com.iquji.mobile.community.component.blur.rememberBackdropState
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface
import com.iquji.mobile.community.component.glass.softShadow
import com.iquji.mobile.community.component.glass.surfaceFinish

/** 卡片视觉风格配置描述符。 */
@Immutable
public data class IqujiCardStyle(
    val shape: Shape,
    val glass: Boolean,
    val shadowLevel: IqujiShadowLevel,
    val contentPadding: PaddingValues,
    val blurRadius: Dp,
)

/** 卡片组件默认配置工厂，兼容极简纯色与半透明毛玻璃两种风格。 */
public object IqujiCardDefaults {
    @Composable
    public fun minimal(
        shape: Shape = IqujiThemeTokens.shapes.panel,
        shadowLevel: IqujiShadowLevel = IqujiShadowLevel.Raised,
        contentPadding: PaddingValues? = null,
    ): IqujiCardStyle =
        IqujiCardStyle(
            shape = shape,
            glass = false,
            shadowLevel = shadowLevel,
            contentPadding = contentPadding ?: PaddingValues(IqujiThemeTokens.spacing.large),
            blurRadius = 0.dp,
        )

    @Composable
    public fun frosted(
        shape: Shape = IqujiThemeTokens.shapes.panel,
        shadowLevel: IqujiShadowLevel = IqujiShadowLevel.Raised,
        contentPadding: PaddingValues? = null,
        blurRadius: Dp = IqujiThemeTokens.config.glass.defaultBlurRadius,
    ): IqujiCardStyle =
        IqujiCardStyle(
            shape = shape,
            glass = true,
            shadowLevel = shadowLevel,
            contentPadding = contentPadding ?: PaddingValues(IqujiThemeTokens.spacing.large),
            blurRadius = blurRadius,
        )
}

/** 极简容器卡片：支持纯净中性表面或半透明实时毛玻璃材质与平滑 G2 圆角。 */
@Composable
public fun IqujiCard(
    modifier: Modifier = Modifier,
    glass: Boolean = IqujiThemeTokens.style.frosted,
    shadowLevel: IqujiShadowLevel = IqujiShadowLevel.Raised,
    shape: Shape = IqujiThemeTokens.shapes.panel,
    contentPadding: PaddingValues = PaddingValues(IqujiThemeTokens.spacing.large),
    content: @Composable ColumnScope.() -> Unit,
) {
    IqujiCard(
        modifier = modifier,
        style = if (glass) {
            IqujiCardDefaults.frosted(shape = shape, shadowLevel = shadowLevel, contentPadding = contentPadding)
        } else {
            IqujiCardDefaults.minimal(shape = shape, shadowLevel = shadowLevel, contentPadding = contentPadding)
        },
        content = content,
    )
}

/** 接收 [IqujiCardStyle] 的标准卡片重载，便于在设计系统层面统一样式。 */
@Composable
public fun IqujiCard(
    style: IqujiCardStyle,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    if (style.glass) {
        IqujiGlassSurface(
            modifier = modifier,
            shape = style.shape,
            blurRadius = style.blurRadius,
            tintColor = tokens.glassSurface,
            elevated = false,
            shadowLevel = style.shadowLevel,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(style.contentPadding),
                verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
                content = content,
            )
        }
    } else {
        Column(
            modifier = modifier
                .softShadow(style.shadowLevel, style.shape)
                .clip(style.shape)
                .background(tokens.surface, style.shape)
                .surfaceFinish()
                .border(IqujiThemeTokens.style.strokeWidth, tokens.hairline, style.shape)
                .padding(style.contentPadding),
            verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
            content = content,
        )
    }
}

/** 分割线方向。 */
public enum class IqujiDividerOrientation { Horizontal, Vertical }

/** 极细分割线：支持水平与垂直方向，以及可选前导缩进，统一使用主题发丝描边色彩。 */
@Composable
public fun IqujiDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = IqujiThemeTokens.style.strokeWidth,
    orientation: IqujiDividerOrientation = IqujiDividerOrientation.Horizontal,
    insetStart: Dp = 0.dp,
) {
    val tokens = IqujiThemeTokens.colors
    val positioned = if (orientation == IqujiDividerOrientation.Horizontal) {
        modifier
            .padding(start = insetStart)
            .fillMaxWidth()
            .height(thickness)
    } else {
        modifier
            .padding(top = insetStart)
            .fillMaxHeight()
            .width(thickness)
    }
    Box(modifier = positioned.background(tokens.hairline))
}

/** 分组章节标题栏：统一呈现标题、可选说明副文案以及右侧文本动作按钮。 */
@Composable
public fun IqujiSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val tokens = IqujiThemeTokens.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            IqujiText(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = IqujiThemeTokens.typography.titleSmall,
                color = tokens.ink,
            )
            subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
                IqujiText(
                    text = sub,
                    style = IqujiThemeTokens.typography.bodySmall,
                    color = tokens.muted,
                )
            }
        }
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            IqujiButton(
                onClick = onActionClick,
                style = IqujiButtonStyle.Text,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
                IqujiText(actionLabel)
            }
        }
    }
}

/** 吸底操作条：通常挂载在 [IqujiScaffold] 底部栏或表单尾端，内置毛玻璃模糊与安全底部边距。 */
@Composable
public fun IqujiStickyBottomBar(
    modifier: Modifier = Modifier,
    glass: Boolean = true,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    content: @Composable RowScope.() -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    val row: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(windowInsets)
                .padding(horizontal = IqujiThemeTokens.spacing.large, vertical = IqujiThemeTokens.spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
    if (glass) {
        GlassSurface(
            modifier = modifier.fillMaxWidth(),
            style = GlassDefaults.floatingBar(
                shape = IqujiThemeTokens.shapes.small,
                tintColor = tokens.glassSurface,
                shadowLevel = IqujiShadowLevel.Raised,
            ),
        ) {
            Column(Modifier.fillMaxWidth()) {
                IqujiDivider()
                row()
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(tokens.surface),
        ) {
            IqujiDivider()
            row()
        }
    }
}

private enum class ScaffoldSlot { BackdropContent, TopBar, BottomBar, Snackbar }

/**
 * 极简页面骨架布局：
 * 1. 自动在顶层建立实时背景采样层，供浮动顶栏与悬浮胶囊底栏进行高斯模糊。
 * 2. 将顶部栏/底部栏高度转化为精确内容内边距，确保滚动内容完整透出。
 * 3. 当任意模态浮层打开时自动对底层内容叠加顺滑的景深高斯模糊。
 */
@Composable
public fun IqujiScaffold(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    content: @Composable (PaddingValues) -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    val backdropState = rememberBackdropState()
    val density = LocalDensity.current

    BackdropHost(state = backdropState) {
        val activeModals = LocalModalBlur.current?.activeModalCount ?: 0
        val modalBlurDp by animateDpAsState(
            targetValue = if (activeModals > 0 && IqujiThemeTokens.config.allowsTransparency) 10.dp else 0.dp,
            animationSpec = MotionDefaults.overlayTween(),
            label = "modalDepthBlur",
        )
        val modalBlurPx = with(density) { modalBlurDp.toPx() }
        val activeBackdrop = LocalBackdrop.current ?: backdropState

        Box(modifier = modifier.fillMaxSize().background(tokens.canvas)) {
            SubcomposeLayout(Modifier.fillMaxSize()) { constraints ->
                val layoutWidth = constraints.maxWidth
                val layoutHeight = constraints.maxHeight
                val loose = constraints.copy(minWidth = 0, minHeight = 0)

                val topMeasurables = topBar?.let { subcompose(ScaffoldSlot.TopBar, it) }.orEmpty()
                val topPlaceables = topMeasurables.map { it.measure(loose) }
                val topInsetPx = contentWindowInsets.getTop(density)
                val topHeight = maxOf(topPlaceables.maxOfOrNull { it.height } ?: 0, topInsetPx)

                val bottomMeasurables = bottomBar?.let { subcompose(ScaffoldSlot.BottomBar, it) }.orEmpty()
                val bottomPlaceables = bottomMeasurables.map { it.measure(loose) }
                val bottomInsetPx = contentWindowInsets.getBottom(density)
                val bottomHeight = maxOf(bottomPlaceables.maxOfOrNull { it.height } ?: 0, bottomInsetPx)

                val contentPadding = PaddingValues(
                    top = with(density) { topHeight.toDp() },
                    bottom = with(density) { bottomHeight.toDp() },
                )

                val contentMeasurables = subcompose(ScaffoldSlot.BackdropContent) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .backdropSource(activeBackdrop)
                            .then(
                                if (modalBlurPx > 0.5f) {
                                    Modifier.graphicsLayer {
                                        renderEffect = BlurEffect(modalBlurPx, modalBlurPx, TileMode.Clamp)
                                    }
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        androidx.compose.runtime.CompositionLocalProvider(LocalBackdrop provides null) {
                            content(contentPadding)
                        }
                    }
                }
                val contentPlaceables = contentMeasurables.map { it.measure(constraints) }

                val snackbarMeasurables = snackbarHost?.let { subcompose(ScaffoldSlot.Snackbar, it) }.orEmpty()
                val snackbarPlaceables = snackbarMeasurables.map { it.measure(loose) }

                layout(layoutWidth, layoutHeight) {
                    contentPlaceables.forEach { it.placeRelative(0, 0) }
                    topPlaceables.forEach { it.placeRelative(0, 0) }
                    bottomPlaceables.forEach { placeable ->
                        val x = (layoutWidth - placeable.width) / 2
                        placeable.placeRelative(x, layoutHeight - placeable.height)
                    }
                    val snackGap = with(density) { 12.dp.roundToPx() }
                    snackbarPlaceables.forEach { placeable ->
                        val x = (layoutWidth - placeable.width) / 2
                        val y = layoutHeight - bottomHeight - placeable.height - snackGap
                        placeable.placeRelative(x, maxOf(topHeight + snackGap, y))
                    }
                }
            }
        }
    }
}
