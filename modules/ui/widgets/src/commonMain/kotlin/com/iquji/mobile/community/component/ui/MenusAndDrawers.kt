package com.iquji.mobile.community.component.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.iquji.mobile.community.component.blur.LocalBackdrop
import com.iquji.mobile.community.component.blur.RegisterModalBlur
import com.iquji.mobile.community.component.core.AnimatedPresence
import com.iquji.mobile.community.component.core.MotionDefaults
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface

/** 弹出上下文菜单条目模型。 */
public data class IqujiMenuItem(
    val key: String,
    val label: String,
    val destructive: Boolean = false,
    val enabled: Boolean = true,
    val selected: Boolean = false,
    val supporting: String? = null,
    val leading: (@Composable () -> Unit)? = null,
    val onClick: () -> Unit,
)

/**
 * 极简毛玻璃上下文菜单（PopupMenu）：
 * 贴合锚点控件就近弹出，提供弹性入场缩放、选中标记及危险操作克制着色。
 */
@Composable
public fun IqujiPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<IqujiMenuItem>,
    modifier: Modifier = Modifier,
    offset: IntOffset = IntOffset(0, 8),
) {
    if (!expanded) return
    val tokens = IqujiThemeTokens.colors
    Popup(
        offset = offset,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        CompositionLocalProvider(IqujiLocalBackdrop provides null) {
            AnimatedPresence(initialScale = 0.94f) {
                GlassSurface(
                    modifier = modifier.widthIn(min = 188.dp, max = 280.dp),
                    style = GlassDefaults.overlay(shape = IqujiThemeTokens.shapes.panel),
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(IqujiThemeTokens.spacing.small),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        items.forEach { item ->
                            key(item.key) {
                                val itemShape = IqujiThemeTokens.shapes.small
                                val foreground = when {
                                    !item.enabled -> tokens.disabledInk
                                    item.destructive -> tokens.critical
                                    item.selected -> tokens.accent
                                    else -> tokens.ink
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(itemShape)
                                        .background(if (item.selected) tokens.controlTint else Color.Transparent, itemShape)
                                        .semantics { if (item.selected) selected = true }
                                        .coreClickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            enabled = item.enabled,
                                            role = Role.Button,
                                        ) {
                                            onDismissRequest()
                                            item.onClick()
                                        }
                                        .heightIn(min = IqujiThemeTokens.style.minimumTouchTarget)
                                        .padding(horizontal = IqujiThemeTokens.spacing.medium, vertical = IqujiThemeTokens.spacing.small + 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    item.leading?.let { lead ->
                                        CompositionLocalProvider(IqujiLocalContentColor provides foreground) {
                                            lead()
                                        }
                                    }
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        IqujiText(
                                            text = item.label,
                                            style = IqujiThemeTokens.typography.bodyMedium.copy(
                                                fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Medium,
                                            ),
                                            color = foreground,
                                        )
                                        item.supporting?.takeIf { it.isNotBlank() }?.let { sub ->
                                            IqujiText(
                                                text = sub,
                                                style = IqujiThemeTokens.typography.bodySmall,
                                                color = tokens.muted,
                                            )
                                        }
                                    }
                                    if (item.selected) {
                                        IqujiCheckMarkIcon(color = tokens.accent)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 侧边抽屉展开方向。 */
public enum class IqujiDrawerSide { Start, End }

/**
 * 极简毛玻璃侧边抽屉（SideDrawer）：
 * 自动联动全局模态景深模糊并隔离内部采样递归，支持左/右呼出、固定头部及页脚插槽。
 */
@Composable
public fun IqujiSideDrawer(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    side: IqujiDrawerSide = IqujiDrawerSide.Start,
    width: Dp = 296.dp,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    val tokens = IqujiThemeTokens.colors
    RegisterModalBlur()
    var panelVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { panelVisible = true }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        CompositionLocalProvider(LocalBackdrop provides null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tokens.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissRequest,
                    ),
                contentAlignment = if (side == IqujiDrawerSide.Start) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                AnimatedVisibility(
                    visible = panelVisible,
                    enter = fadeIn(MotionDefaults.overlayTween()) + slideInHorizontally(MotionDefaults.gentleSpring()) { fullWidth ->
                        if (side == IqujiDrawerSide.Start) -fullWidth else fullWidth
                    },
                    exit = fadeOut(MotionDefaults.controlTween()) + slideOutHorizontally(MotionDefaults.controlTween()) { fullWidth ->
                        if (side == IqujiDrawerSide.Start) -fullWidth else fullWidth
                    },
                ) {
                    GlassSurface(
                        modifier = modifier
                            .fillMaxHeight()
                            .width(width)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {},
                            ),
                        style = GlassDefaults.overlay(shape = IqujiThemeTokens.shapes.small),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .padding(horizontal = IqujiThemeTokens.spacing.large, vertical = IqujiThemeTokens.spacing.medium),
                            verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
                        ) {
                            header?.let { slot ->
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    content = slot,
                                )
                                IqujiDivider()
                            }
                            Column(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                content = content,
                            )
                            footer?.let { slot ->
                                IqujiDivider()
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    content = slot,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 面包屑路径节点描述。 */
public data class IqujiBreadcrumbItem(
    val key: String,
    val label: String,
    val onClick: (() -> Unit)? = null,
)

/**
 * 极简水平面包屑导航栏（Breadcrumb）：
 * 支持多层级路径回跳与末尾当前位置自动加粗高亮，当路径超出屏幕宽度时自动平滑横向滚动。
 */
@Composable
public fun IqujiBreadcrumb(
    items: List<IqujiBreadcrumbItem>,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val tokens = IqujiThemeTokens.colors
    val itemShape = IqujiThemeTokens.shapes.small
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.extraSmall),
    ) {
        items.forEachIndexed { index, item ->
            key(item.key) {
                val isLast = index == items.lastIndex
                val clickAction = item.onClick
                Box(
                    modifier = Modifier
                        .clip(itemShape)
                        .then(
                            if (clickAction != null && !isLast) {
                                Modifier
                                    .coreClickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        enabled = true,
                                        role = Role.Button,
                                        onClick = clickAction,
                                    )
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            } else {
                                Modifier
                            },
                        )
                        .padding(horizontal = IqujiThemeTokens.spacing.small, vertical = IqujiThemeTokens.spacing.extraSmall),
                    contentAlignment = Alignment.Center,
                ) {
                    IqujiText(
                        text = item.label,
                        style = IqujiThemeTokens.typography.labelMedium.copy(
                            fontWeight = if (isLast) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = if (isLast) tokens.ink else tokens.muted,
                    )
                }
                if (!isLast) {
                    IqujiChevronRightIcon(color = tokens.subtle)
                }
            }
        }
    }
}
