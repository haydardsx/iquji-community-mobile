package com.iquji.mobile.community.component.core

import androidx.compose.runtime.Immutable

/** 纯 Kotlin 跨平台日历日期模型（ISO 公历，月份 `1..12`，日 `1..31`）。 */
@Immutable
public data class CalendarDate(
    val year: Int,
    val month: Int,
    val day: Int,
) {
    init {
        require(month in 1..12) { "月份必须在 1..12 之间：$month" }
        require(day in 1..daysInMonth(year, month)) { "日期超出当月天数：$year-$month-$day" }
    }
}

private const val MILLIS_PER_DAY = 86_400_000L

private fun floorDivLong(value: Long, divisor: Long): Long {
    var result = value / divisor
    if ((value xor divisor) < 0L && result * divisor != value) {
        result -= 1L
    }
    return result
}

/** 判断公历年份是否为闰年。 */
public fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

/** 返回公历指定年月的总天数（`28..31`）。 */
public fun daysInMonth(year: Int, month: Int): Int {
    require(month in 1..12) { "月份必须在 1..12 之间：$month" }
    return when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> error("Invalid month: $month")
    }
}

/** 将 UTC 毫秒时间戳转换为公历 [CalendarDate]（按 UTC 当日零点对齐）。 */
public fun utcMillisToCalendarDate(epochMillis: Long): CalendarDate {
    val z = floorDivLong(epochMillis, MILLIS_PER_DAY) + 719_468L
    val era = (if (z >= 0L) z else z - 146_096L) / 146_097L
    val doe = z - era * 146_097L
    val yoe = (doe - doe / 1_460L + doe / 36_524L - doe / 146_096L) / 365L
    val y = yoe + era * 400L
    val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
    val mp = (5L * doy + 2L) / 153L
    val d = doy - (153L * mp + 2L) / 5L + 1L
    val m = mp + if (mp < 10L) 3L else -9L
    val resolvedYear = y + if (m <= 2L) 1L else 0L
    return CalendarDate(resolvedYear.toInt(), m.toInt(), d.toInt())
}

/** 将公历 [CalendarDate] 转换为当日 UTC 零点毫秒时间戳。 */
public fun calendarDateToUtcMillis(date: CalendarDate): Long {
    val yr = date.year.toLong() - if (date.month <= 2) 1L else 0L
    val era = (if (yr >= 0L) yr else yr - 399L) / 400L
    val yoe = yr - era * 400L
    val monthOffset = date.month + if (date.month > 2) -3 else 9
    val doy = (153L * monthOffset + 2L) / 5L + date.day - 1L
    val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
    val epochDays = era * 146_097L + doe - 719_468L
    return epochDays * MILLIS_PER_DAY
}

/** 计算指定日期为星期几，以周日为 `0`、周一为 `1`、…、周六为 `6`。 */
public fun dayOfWeekSundayZero(date: CalendarDate): Int {
    val epochDays = floorDivLong(calendarDateToUtcMillis(date), MILLIS_PER_DAY)
    return (epochDays + 4L).mod(7)
}

/** 平移公历月份并返回新的 `(year, month)` 二元组。 */
public fun shiftCalendarMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
    require(month in 1..12) { "月份必须在 1..12 之间：$month" }
    val totalMonths = year * 12 + (month - 1) + deltaMonths
    val nextYear = floorDivLong(totalMonths.toLong(), 12L).toInt()
    val nextMonth = totalMonths.mod(12) + 1
    return nextYear to nextMonth
}

/**
 * 构建用于周日至周六 7 列网格渲染的月视图单元格列表。
 *
 * 列表长度为 7 的整数倍（通常 35 或 42），首尾空白槽位填充 `null`。
 */
public fun buildMonthGrid(year: Int, month: Int): List<CalendarDate?> {
    val totalDays = daysInMonth(year, month)
    val leadingBlanks = dayOfWeekSundayZero(CalendarDate(year, month, 1))
    val rawCount = leadingBlanks + totalDays
    val totalCells = ((rawCount + 6) / 7) * 7
    return List(totalCells) { index ->
        val day = index - leadingBlanks + 1
        if (day in 1..totalDays) CalendarDate(year, month, day) else null
    }
}
