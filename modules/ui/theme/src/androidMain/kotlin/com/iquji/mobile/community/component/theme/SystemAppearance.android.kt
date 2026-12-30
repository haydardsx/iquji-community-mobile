package com.iquji.mobile.community.component.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.MotionDurationScale

/** 复用 Compose 窗口对系统动画时长的观察，关闭动画时也停用持续反馈。 */
@Composable
internal actual fun systemAppearance(): SystemAppearance {
    val scale = rememberCoroutineScope().coroutineContext[MotionDurationScale]
    return SystemAppearance(reducedMotion = scale?.scaleFactor == 0f)
}
