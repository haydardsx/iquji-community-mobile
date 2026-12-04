package com.iquji.mobile.community.component.core

import androidx.compose.runtime.Immutable
import kotlin.math.roundToInt

/** 纯 Kotlin 跨平台 24 小时制时间模型（小时 `0..23`，分钟 `0..59`）。 */
@Immutable
public data class TimeValue(
    val hour24: Int,
    val minute: Int,
) {
    init {
        require(hour24 in 0..23) { "小时必须在 0..23 之间：$hour24" }
        require(minute in 0..59) { "分钟必须在 0..59 之间：$minute" }
    }

    /** 格式化为两位数 24 小时字符串，例如 `"09:05"`。 */
    public fun format24Hour(): String =
        "${hour24.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

    /** 转换为 12 小时显示文字列与是否为下午标记 (`AM`/`PM`)。 */
    public fun format12Hour(): Pair<String, Boolean> {
        val isPm = hour24 >= 12
        val hour12 = when (val mod = hour24 % 12) {
            0 -> 12
            else -> mod
        }
        return "${hour12.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}" to isPm
    }
}

/** 滚轮选择器根据首项索引与偏移像素计算最居中项的下标。 */
public fun computeWheelCenteredIndex(
    firstVisibleIndex: Int,
    firstVisibleOffsetPx: Int,
    itemExtentPx: Int,
    itemCount: Int,
): Int {
    if (itemCount <= 0) return 0
    val safeExtent = itemExtentPx.coerceAtLeast(1)
    val fractionalShift = (-firstVisibleOffsetPx).toFloat() / safeExtent.toFloat()
    val rawIndex = firstVisibleIndex + fractionalShift.roundToInt()
    return rawIndex.coerceIn(0, itemCount - 1)
}

/** 将左滑手势横向偏移钳制在 `[-maxRevealPx, 0f]` 之间。 */
public fun clampSwipeRevealOffset(
    rawOffsetPx: Float,
    maxRevealPx: Float,
): Float {
    val limit = maxRevealPx.coerceAtLeast(0f)
    return rawOffsetPx.coerceIn(-limit, 0f)
}

/** 根据释放位置与横向滑动速度判定目标停靠位移（打开揭示区或平滑回弹关闭）。 */
public fun resolveSwipeRevealTarget(
    offsetPx: Float,
    maxRevealPx: Float,
    velocityXPxPerSec: Float = 0f,
): Float {
    val limit = maxRevealPx.coerceAtLeast(0f)
    if (limit <= 0f) return 0f
    return when {
        velocityXPxPerSec < -480f -> -limit
        velocityXPxPerSec > 480f -> 0f
        offsetPx <= -limit * 0.42f -> -limit
        else -> 0f
    }
}
