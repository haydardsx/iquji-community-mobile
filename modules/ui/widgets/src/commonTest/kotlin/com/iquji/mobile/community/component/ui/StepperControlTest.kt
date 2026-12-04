package com.iquji.mobile.community.component.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StepperControlTest {
    @Test
    fun stepperClampsInitialAndUpdatedValues() {
        assertEquals(0, nextStepperValue(-4, 0, 10, 2, false))
        assertEquals(10, nextStepperValue(9, 0, 10, 2, true))
        assertEquals(7, nextStepperValue(5, 0, 10, 2, true))
    }

    @Test
    fun stepperHandlesFullIntegerRangeWithoutOverflow() {
        assertEquals(Int.MAX_VALUE, nextStepperValue(Int.MAX_VALUE - 1, Int.MIN_VALUE, Int.MAX_VALUE, 10, true))
        assertEquals(Int.MIN_VALUE, nextStepperValue(Int.MIN_VALUE + 1, Int.MIN_VALUE, Int.MAX_VALUE, 10, false))
    }

    @Test
    fun stepperRequiresAnOrderedRangeAndPositiveStep() {
        assertFailsWith<IllegalArgumentException> { nextStepperValue(0, 2, 1, 1, true) }
        assertFailsWith<IllegalArgumentException> { nextStepperValue(0, 0, 1, 0, true) }
    }
}
