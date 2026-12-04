package com.iquji.mobile.community.component.core

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** 可保存展开状态的状态容器，适用于折叠面板与手风琴组件。 */
@Stable
public class CollapsibleState(initialExpanded: Boolean = false) {
    public var expanded: Boolean by mutableStateOf(initialExpanded)
        private set

    /** 展开面板内容。 */
    public fun expand() {
        expanded = true
    }

    /** 折叠面板内容。 */
    public fun collapse() {
        expanded = false
    }

    /** 切换当前展开或折叠状态。 */
    public fun toggle() {
        expanded = !expanded
    }

    public companion object {
        public val Saver: Saver<CollapsibleState, Boolean> = Saver(
            save = { it.expanded },
            restore = { CollapsibleState(it) },
        )
    }
}

/** 记住并在配置变更后保留折叠状态。 */
@Composable
public fun rememberCollapsibleState(initialExpanded: Boolean = false): CollapsibleState =
    rememberSaveable(saver = CollapsibleState.Saver) { CollapsibleState(initialExpanded) }

/** 无默认样式的折叠面板行为原语，遵循全局 `reducedMotion` 动效配置。 */
@Composable
public fun CoreCollapsible(
    expanded: Boolean,
    modifier: Modifier = Modifier,
    enter: EnterTransition = fadeIn(MotionDefaults.controlTween()) + expandVertically(MotionDefaults.gentleSpring()),
    exit: ExitTransition = fadeOut(MotionDefaults.controlTween()) + shrinkVertically(MotionDefaults.controlTween()),
    header: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        header()
        AnimatedVisibility(visible = expanded, enter = enter, exit = exit) {
            content()
        }
    }
}

/** 无默认样式的分页骨架原语，只负责页码计算与边界禁用控制。 */
@Composable
public fun CorePagination(
    page: Int,
    pageSize: Int,
    total: Int,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    previousButton: @Composable (enabled: Boolean, onClick: () -> Unit) -> Unit,
    summary: @Composable (PageMetrics) -> Unit,
    nextButton: @Composable (enabled: Boolean, onClick: () -> Unit) -> Unit,
) {
    val metrics = computePageMetrics(page, pageSize, total)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        previousButton(metrics.page > 1) { onPageChange(metrics.page - 1) }
        summary(metrics)
        nextButton(metrics.page < metrics.pages) { onPageChange(metrics.page + 1) }
    }
}
