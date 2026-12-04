package com.iquji.mobile.community.component.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalendarMathTest {
    @Test
    fun leapYearsFollowGregorianRules() {
        assertFalse(isLeapYear(1900))
        assertTrue(isLeapYear(2000))
        assertTrue(isLeapYear(2024))
        assertFalse(isLeapYear(2026))
        assertEquals(29, daysInMonth(2024, 2))
        assertEquals(28, daysInMonth(2026, 2))
    }

    @Test
    fun epochAndNegativeMillisRoundTripAccurately() {
        val epoch = CalendarDate(1970, 1, 1)
        assertEquals(0L, calendarDateToUtcMillis(epoch))
        assertEquals(epoch, utcMillisToCalendarDate(0L))

        val preEpoch = CalendarDate(1969, 12, 31)
        assertEquals(-86_400_000L, calendarDateToUtcMillis(preEpoch))
        assertEquals(preEpoch, utcMillisToCalendarDate(-1L))

        val target = CalendarDate(2026, 12, 3)
        val millis = calendarDateToUtcMillis(target)
        assertEquals(target, utcMillisToCalendarDate(millis))
        assertEquals(4, dayOfWeekSundayZero(target)) // 2026-12-03 is Thursday
    }

    @Test
    fun monthShiftingCrossesYearBoundariesCleanly() {
        assertEquals(2025 to 12, shiftCalendarMonth(2026, 1, -1))
        assertEquals(2027 to 1, shiftCalendarMonth(2026, 12, 1))
        assertEquals(2024 to 2, shiftCalendarMonth(2026, 2, -24))
    }

    @Test
    fun monthGridPadsLeadingAndTrailingSlotsToSevenColumns() {
        val dec2026 = buildMonthGrid(2026, 12)
        // 2026-12-01 is Tuesday (dayOfWeekSundayZero == 2), 31 days -> 33 cells -> 35 padded
        assertEquals(35, dec2026.size)
        assertNull(dec2026[0])
        assertNull(dec2026[1])
        assertEquals(CalendarDate(2026, 12, 1), dec2026[2])
        assertEquals(CalendarDate(2026, 12, 31), dec2026[32])
        assertNull(dec2026[33])
        assertNull(dec2026[34])
    }
}
