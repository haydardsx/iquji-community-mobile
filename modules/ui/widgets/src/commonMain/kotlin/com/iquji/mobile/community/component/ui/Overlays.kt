package com.iquji.mobile.community.component.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.CoreDialog
import com.iquji.mobile.community.component.core.CoreModalSheet
import com.iquji.mobile.community.component.core.NoticeHost
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.glass.GlassSurface
import com.iquji.mobile.community.component.glass.softShadow
import com.iquji.mobile.community.component.theme.contrastingContentColor

/** 底部操作列表单项描述。 */
public data class IqujiActionItem(
    val key: String,
    val label: String,
    val destructive: Boolean = false,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/**
 * 悬浮液态毛玻璃对话框基座：
 * 透明背景遮罩下联动底层界面景深模糊，本体以高密度半透明玻璃容器呈现实心与通透层次。
 */
@Composable
public fun IqujiGlassDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    val dialogShape = IqujiThemeTokens.shapes.overlay

    CoreDialog(onDismissRequest = onDismissRequest) {
        GlassSurface(
            modifier = modifier
                .padding(horizontal = 24.dp)
                .widthIn(min = 280.dp, max = 380.dp),
            style = GlassDefaults.overlay(shape = dialogShape),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = IqujiThemeTokens.spacing.extraLarge, vertical = IqujiThemeTokens.spacing.large),
                verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
            ) {
                CompositionLocalProvider(IqujiLocalContentColor provides tokens.ink) {
                    content()
                }
            }
        }
    }
}

/** 二次确认毛玻璃对话框，确认与取消优先并排，窄屏或较大字体时分行。 */
@Composable
public fun IqujiConfirmDialog(
    onDismissRequest: () -> Unit,
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
) {
    val tokens = IqujiThemeTokens.colors
    IqujiGlassDialog(onDismissRequest = onDismissRequest, modifier = modifier) {
        IqujiText(
            text = title,
            style = IqujiThemeTokens.typography.titleMedium,
            color = tokens.ink,
            modifier = Modifier.semantics { heading() },
        )
        IqujiText(
            text = message,
            modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            style = IqujiThemeTokens.typography.bodyMedium,
            color = tokens.muted,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(top = IqujiThemeTokens.spacing.extraSmall),
            horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small),
        ) {
            IqujiButton(onDismissRequest, style = IqujiButtonStyle.Secondary) {
                IqujiText(dismissLabel)
            }
            val primary = IqujiButtonDefaults.colors()
            val confirmColors = if (destructive) {
                val danger = tokens.critical
                primary.copy(
                    containerColor = danger,
                    pressedContainerColor = danger,
                    contentColor = contrastingContentColor(danger),
                )
            } else primary
            IqujiButton(onClick = onConfirm, colors = confirmColors) { IqujiText(confirmLabel) }
        }
    }
}

/** 底部滑动毛玻璃动作抽屉容器，提供拖动手柄装饰、外部蒙层遮罩与底层景深模糊联动。 */
@Composable
public fun IqujiActionSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    val sheetShape = IqujiThemeTokens.shapes.sheet

    CoreModalSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        scrimColor = tokens.scrim,
    ) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .navigationBarsPadding(),
            style = GlassDefaults.overlay(shape = sheetShape),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = IqujiThemeTokens.spacing.large, vertical = IqujiThemeTokens.spacing.medium),
                verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.extraSmall),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 8.dp)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(tokens.hairlineStrong, CircleShape),
                )
                CompositionLocalProvider(IqujiLocalContentColor provides tokens.ink) {
                    content()
                }
            }
        }
    }
}

/** 结构化动作条目列表驱动的底部滑动毛玻璃抽屉。 */
@Composable
public fun IqujiActionSheet(
    onDismissRequest: () -> Unit,
    items: List<IqujiActionItem>,
    modifier: Modifier = Modifier,
    title: String? = null,
    cancelLabel: String? = null,
) {
    val tokens = IqujiThemeTokens.colors
    IqujiActionSheet(onDismissRequest = onDismissRequest, modifier = modifier) {
        title?.let { sheetTitle ->
            IqujiText(
                text = sheetTitle,
                style = IqujiThemeTokens.typography.labelLarge,
                color = tokens.muted,
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .semantics { heading() },
            )
        }
        items.forEachIndexed { index, item ->
            val itemInteractions = androidx.compose.runtime.remember {
                androidx.compose.foundation.interaction.MutableInteractionSource()
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(IqujiThemeTokens.shapes.control)
                    .coreClickable(
                        interactionSource = itemInteractions,
                        enabled = item.enabled,
                        role = Role.Button,
                        onClick = {
                            item.onClick()
                            onDismissRequest()
                        },
                    )
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IqujiText(
                    text = item.label,
                    style = IqujiThemeTokens.typography.bodyLarge.copy(
                        fontWeight = if (item.destructive) FontWeight.Medium else FontWeight.Normal,
                    ),
                    color = when {
                        !item.enabled -> tokens.disabledInk
                        item.destructive -> tokens.critical
                        else -> tokens.ink
                    },
                )
            }
            if (index < items.lastIndex) {
                IqujiDivider()
            }
        }
        cancelLabel?.let { cancel ->
            Box(Modifier.padding(top = 8.dp)) {
                IqujiButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.fillMaxWidth(),
                    style = IqujiButtonStyle.Secondary,
                ) {
                    IqujiText(cancel)
                }
            }
        }
    }
}

/**
 * 极简悬浮毛玻璃轻提示宿主（零 Material 依赖），仅支持同时展示一条轻提示并附带操作按钮。
 */
@Composable
public fun IqujiSnackbarHost(
    state: IqujiSnackbarState,
    modifier: Modifier = Modifier,
) {
    val tokens = IqujiThemeTokens.colors
    NoticeHost(hostState = state, modifier = modifier) { data ->
        GlassSurface(
            modifier = Modifier
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .widthIn(min = 240.dp, max = 380.dp),
            style = GlassDefaults.floatingBar(
                shape = IqujiThemeTokens.shapes.panel,
                tintColor = tokens.glassOverlay,
                shadowLevel = IqujiShadowLevel.Floating,
            ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = IqujiThemeTokens.spacing.large, vertical = IqujiThemeTokens.spacing.medium),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
            ) {
                IqujiText(
                    text = data.message,
                    style = IqujiThemeTokens.typography.bodyMedium,
                    color = tokens.ink,
                    modifier = Modifier.weight(1f),
                )
                data.actionLabel?.let { label ->
                    IqujiButton(
                        onClick = { data.performAction() },
                        style = IqujiButtonStyle.Text,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        IqujiText(label)
                    }
                }
            }
        }
    }
}

/** 极简计数微标：支持纯红点态 (`dot = true`)、单独渲染胶囊或包裹锚点控件并在右上角定位展示。 */
@Composable
public fun IqujiCountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    emphasized: Boolean = true,
    dot: Boolean = false,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    val tokens = IqujiThemeTokens.colors
    val container = if (emphasized) tokens.accent else tokens.controlPressed
    val pill: @Composable (Modifier) -> Unit = { pillModifier ->
        if (dot) {
            Box(
                modifier = pillModifier
                    .softShadow(IqujiShadowLevel.Subtle, CircleShape)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(container, CircleShape),
            )
        } else if (count > 0) {
            val label = if (count > 99) "99+" else count.toString()
            val foreground = if (emphasized) tokens.accentContrast else tokens.ink
            Box(
                modifier = pillModifier
                    .softShadow(IqujiShadowLevel.Subtle, CircleShape)
                    .clip(CircleShape)
                    .background(container, CircleShape)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                IqujiText(
                    text = label,
                    style = IqujiThemeTokens.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = foreground,
                )
            }
        }
    }

    if (content == null) {
        pill(modifier)
    } else {
        Box(modifier = modifier) {
            content()
            pill(Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp))
        }
    }
}

/** 通用底部毛玻璃模态面板：支持标准标题栏、可滚动业务内容或自定义底部操作区。 */
@Composable
public fun IqujiModalSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    IqujiActionSheet(onDismissRequest = onDismissRequest, modifier = modifier) {
        if (!title.isNullOrBlank() || !subtitle.isNullOrBlank()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.extraSmall),
            ) {
                title?.takeIf { it.isNotBlank() }?.let { headingText ->
                    IqujiText(
                        text = headingText,
                        style = IqujiThemeTokens.typography.titleMedium,
                        color = tokens.ink,
                        modifier = Modifier.semantics { heading() },
                    )
                }
                subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
                    IqujiText(
                        text = sub,
                        style = IqujiThemeTokens.typography.bodySmall,
                        color = tokens.muted,
                    )
                }
            }
        }
        content()
    }
}

/**
 * 带文本输入的毛玻璃确认对话框：内置合法性校验提示与自动提交反馈。
 */
@Composable
public fun IqujiInputDialog(
    onDismissRequest: () -> Unit,
    title: String,
    fieldLabel: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialValue: String = "",
    placeholder: String = "",
    message: String? = null,
    validate: (String) -> String? = { null },
) {
    val tokens = IqujiThemeTokens.colors
    var draft by rememberSaveable { mutableStateOf(initialValue) }
    var submittedError by rememberSaveable { mutableStateOf<String?>(null) }

    IqujiGlassDialog(onDismissRequest = onDismissRequest, modifier = modifier) {
        IqujiText(
            text = title,
            style = IqujiThemeTokens.typography.titleMedium,
            color = tokens.ink,
            modifier = Modifier.semantics { heading() },
        )
        message?.takeIf { it.isNotBlank() }?.let { body ->
            IqujiText(
                text = body,
                modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                style = IqujiThemeTokens.typography.bodySmall,
                color = tokens.muted,
            )
        }
        IqujiFieldShell(
            value = draft,
            onValueChange = { next ->
                draft = next
                if (submittedError != null) {
                    submittedError = validate(next)
                }
            },
            label = fieldLabel,
            placeholder = placeholder,
            isError = submittedError != null,
            supportingText = submittedError,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(top = IqujiThemeTokens.spacing.extraSmall),
            horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small),
        ) {
            IqujiButton(onDismissRequest, style = IqujiButtonStyle.Secondary) {
                IqujiText(dismissLabel)
            }
            IqujiButton(
                onClick = {
                    val error = validate(draft)
                    if (error != null) {
                        submittedError = error
                    } else {
                        onConfirm(draft)
                    }
                },
                style = IqujiButtonStyle.Primary,
            ) {
                IqujiText(confirmLabel)
            }
        }
    }
}

/** 极简错误反馈卡片：内嵌重试按钮并附带轻微警示半透明层。 */
@Composable
public fun IqujiErrorState(
    title: String,
    message: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IqujiStatusBanner(title, message, modifier, tone = IqujiStatusTone.Critical) {
        IqujiButton(onRetry, style = IqujiButtonStyle.Secondary) {
            IqujiText(retryLabel)
        }
    }
}
