package com.iquji.mobile.community.component.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.core.pressScale
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface
import com.iquji.mobile.community.component.glass.softShadow

/** 导航目的地数据模型，适用于底部浮动栏及顶部平铺页签栏。 */
public data class IqujiDestination(
    val key: String,
    val label: String,
    val icon: (@Composable () -> Unit)? = null,
    val enabled: Boolean = true,
)

/**
 * 悬浮毛玻璃顶部标题栏：采用通透半透明背景模糊、细底分割线与轻柔标题排版。
 */
@Composable
public fun IqujiAppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    glass: Boolean = true,
    windowInsets: WindowInsets = WindowInsets.statusBars,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val tokens = IqujiThemeTokens.colors
    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(windowInsets)
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
        ) {
            navigationIcon?.let { it() }
            Column(Modifier.weight(1f)) {
                IqujiText(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = IqujiThemeTokens.typography.titleMedium,
                    color = tokens.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                subtitle?.let { sub ->
                    IqujiText(
                        text = sub,
                        style = IqujiThemeTokens.typography.bodySmall,
                        color = tokens.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            actions?.let { slot ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small),
                    content = slot,
                )
            }
        }
    }

    if (glass) {
        Column(modifier = modifier.fillMaxWidth()) {
            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                style = GlassDefaults.surface(
                    shape = androidx.compose.ui.graphics.RectangleShape,
                    blurRadius = IqujiThemeTokens.config.glass.overlayBlurRadius,
                    tintColor = tokens.glassSurface,
                    elevated = false,
                    shadowLevel = IqujiShadowLevel.None,
                ),
            ) {
                rowContent()
            }
        }
    } else {
        Column(modifier = modifier.fillMaxWidth().background(tokens.surface)) {
            rowContent()
            IqujiDivider()
        }
    }
}

/**
 * 悬浮毛玻璃胶囊底部导航栏，附带滑动指示胶囊、实时背景高斯模糊和柔和投影。
 */
@Composable
public fun IqujiBottomNavigation(
    destinations: List<IqujiDestination>,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
) {
    if (destinations.isEmpty()) return
    val tokens = IqujiThemeTokens.colors
    val pillShape = IqujiThemeTokens.shapes.pill
    val activeIndex = destinations.indexOfFirst { it.key == selected }
    val labelHeight = with(LocalDensity.current) { IqujiThemeTokens.typography.labelSmall.lineHeight.toDp() }
    val iconHeight = if (destinations.any { it.icon != null }) 20.dp else 0.dp
    val itemHeight = maxOf(54.dp, labelHeight + iconHeight + IqujiThemeTokens.spacing.small)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(windowInsets)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            style = GlassDefaults.floatingBar(
                shape = pillShape,
                blurRadius = IqujiThemeTokens.config.glass.overlayBlurRadius,
                tintColor = tokens.glassElevated,
                shadowLevel = IqujiShadowLevel.Floating,
            ),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp)
                    .height(itemHeight),
            ) {
                val slotWidth = maxWidth / destinations.size
                if (activeIndex >= 0) {
                    val indicatorOffset by animateDpAsState(
                        targetValue = slotWidth * activeIndex,
                        animationSpec = MotionDefaults.indicatorSpring(),
                        label = "bottomNavIndicatorOffset",
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(slotWidth)
                            .fillMaxHeight()
                            .clip(pillShape)
                            .background(tokens.controlTint, pillShape),
                    )
                }

                Row(modifier = Modifier.fillMaxWidth().fillMaxHeight().selectableGroup()) {
                    destinations.forEach { destination ->
                        key(destination.key) {
                            val active = destination.key == selected
                            val interactions = remember { MutableInteractionSource() }
                            val targetTint = when {
                                !destination.enabled -> tokens.disabledInk
                                active -> tokens.accent
                                else -> tokens.muted
                            }
                            val tint by animateColorAsState(
                                targetValue = targetTint,
                                animationSpec = MotionDefaults.controlTween(),
                                label = "navTint",
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .pressScale(interactions, destination.enabled, targetScale = 0.94f)
                                    .clip(pillShape)
                                    .semantics { this.selected = active }
                                    .coreClickable(
                                        interactionSource = interactions,
                                        enabled = destination.enabled,
                                        role = Role.Tab,
                                        onClick = { onSelected(destination.key) },
                                    ),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                destination.icon?.let { iconSlot ->
                                    Box(Modifier.size(20.dp).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                                        CompositionLocalProvider(IqujiLocalContentColor provides tint) {
                                            iconSlot()
                                        }
                                    }
                                }
                                IqujiText(
                                    text = destination.label,
                                    color = tint,
                                    style = IqujiThemeTokens.typography.labelSmall.copy(
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 通过选项模型与图标槽位构建底部毛玻璃胶囊导航栏的便捷重载。 */
@Composable
public fun IqujiBottomNavigation(
    destinations: List<IqujiChoice>,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    icon: @Composable (IqujiChoice) -> Unit,
) {
    IqujiBottomNavigation(
        destinations = destinations.map { choice ->
            IqujiDestination(
                key = choice.key,
                label = choice.label,
                enabled = choice.enabled,
                icon = { icon(choice) },
            )
        },
        selected = selected,
        onSelected = onSelected,
        modifier = modifier,
        windowInsets = windowInsets,
    )
}

/** 轻量胶囊页签条，适用于页面顶部视图切换与分段筛选。 */
@Composable
public fun IqujiNavigationTabs(
    destinations: List<IqujiChoice>,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (destinations.isEmpty()) return
    val tokens = IqujiThemeTokens.colors
    val containerShape = IqujiThemeTokens.shapes.control
    val tabShape = IqujiThemeTokens.shapes.small

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(tokens.controlTint, containerShape)
            .border(IqujiThemeTokens.style.strokeWidth, tokens.hairline, containerShape)
            .padding(4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.extraSmall),
        ) {
            destinations.forEach { destination ->
                key(destination.key) {
                    val active = destination.key == selected
                    val interactions = remember { MutableInteractionSource() }
                    val bg by animateColorAsState(
                        targetValue = if (active) tokens.surface else androidx.compose.ui.graphics.Color.Transparent,
                        animationSpec = MotionDefaults.controlTween(),
                        label = "tabBg",
                    )
                    val fg by animateColorAsState(
                        targetValue = when {
                            !destination.enabled -> tokens.disabledInk
                            active -> tokens.ink
                            else -> tokens.muted
                        },
                        animationSpec = MotionDefaults.controlTween(),
                        label = "tabFg",
                    )
                    Box(
                        modifier = Modifier
                            .then(if (active) Modifier.softShadow(IqujiShadowLevel.Subtle, tabShape) else Modifier)
                            .clip(tabShape)
                            .background(bg, tabShape)
                            .semantics { this.selected = active }
                            .coreClickable(
                                interactionSource = interactions,
                                enabled = destination.enabled,
                                role = Role.Tab,
                                onClick = { onSelected(destination.key) },
                            )
                            .sizeIn(
                                minWidth = IqujiThemeTokens.style.minimumTouchTarget,
                                minHeight = IqujiThemeTokens.style.minimumTouchTarget,
                            )
                            .padding(horizontal = IqujiThemeTokens.spacing.medium, vertical = IqujiThemeTokens.spacing.extraSmall + 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        IqujiText(
                            text = destination.label,
                            color = fg,
                            style = IqujiThemeTokens.typography.labelLarge.copy(
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
