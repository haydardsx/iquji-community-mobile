package com.iquji.mobile.community.component.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.coreClickable
import com.iquji.mobile.community.component.core.pressScale
import com.iquji.mobile.community.component.glass.softShadow
import com.iquji.mobile.community.component.glass.surfaceFinish

/**
 * 极简分组设置容器，使用纯净半透明表面、细描边与柔和轻阴影组织条目。
 */
@Composable
public fun IqujiSettingsGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    glass: Boolean = IqujiThemeTokens.style.frosted,
    shape: Shape = IqujiThemeTokens.shapes.panel,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = IqujiThemeTokens.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.small),
    ) {
        if (!title.isNullOrBlank()) {
            IqujiText(
                text = title,
                modifier = Modifier.semantics { heading() }.padding(horizontal = 4.dp),
                style = IqujiThemeTokens.typography.labelLarge,
                color = tokens.muted,
            )
        }
        if (glass) {
            IqujiGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = shape,
                shadowLevel = IqujiShadowLevel.Raised,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    content = content,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .softShadow(IqujiShadowLevel.Raised, shape)
                    .clip(shape)
                    .background(tokens.surface, shape)
                    .surfaceFinish()
                    .border(IqujiThemeTokens.style.strokeWidth, tokens.hairline, shape)
                    .padding(vertical = 4.dp),
                content = content,
            )
        }
    }
}

/**
 * 列表条目设置行：支持主副文案、前后插槽以及按压缩放反馈。
 */
@Composable
public fun IqujiSettingsRow(
    headline: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    supporting: (@Composable () -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val tokens = IqujiThemeTokens.colors
    val interactions = remember { MutableInteractionSource() }
    val rowModifier = modifier
        .fillMaxWidth()
        .then(
            if (onClick != null) {
                Modifier
                    .pressScale(interactions, enabled, targetScale = 0.985f)
                    .coreClickable(interactions, enabled = enabled, role = Role.Button, onClick = onClick)
            } else {
                Modifier
            },
        )
        .heightIn(min = maxOf(48.dp, 54.dp * IqujiThemeTokens.config.spacingPreset.factor))
        .padding(horizontal = IqujiThemeTokens.spacing.large, vertical = IqujiThemeTokens.spacing.medium)

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium),
    ) {
        leading?.let { slot ->
            CompositionLocalProvider(
                IqujiLocalContentColor provides if (enabled) tokens.muted else tokens.disabledInk,
            ) {
                Box(contentAlignment = Alignment.Center) { slot() }
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            CompositionLocalProvider(
                IqujiLocalContentColor provides if (enabled) tokens.ink else tokens.disabledInk,
                IqujiLocalTextStyle provides IqujiThemeTokens.typography.bodyLarge,
            ) {
                headline()
            }
            supporting?.let { slot ->
                CompositionLocalProvider(
                    IqujiLocalContentColor provides if (enabled) tokens.muted else tokens.disabledInk,
                    IqujiLocalTextStyle provides IqujiThemeTokens.typography.bodySmall,
                ) {
                    slot()
                }
            }
        }
        trailing?.let { slot ->
            CompositionLocalProvider(
                IqujiLocalContentColor provides if (enabled) tokens.muted else tokens.disabledInk,
                IqujiLocalTextStyle provides IqujiThemeTokens.typography.bodyMedium,
            ) {
                slot()
            }
        }
    }
}
