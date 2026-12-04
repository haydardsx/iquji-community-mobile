package com.iquji.mobile.community.component.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SliderControlTest {
    @Test
    fun sliderClampsValuesAtTheRangeEdges() {
        assertEquals(0f, boundedSliderValue(-2f, 0f..10f))
        assertEquals(6.5f, boundedSliderValue(6.5f, 0f..10f))
        assertEquals(10f, boundedSliderValue(12f, 0f..10f))
    }

    @Test
    fun sliderRejectsNonFiniteValuesAndInvalidRanges() {
        assertFailsWith<IllegalArgumentException> { boundedSliderValue(Float.NaN, 0f..10f) }
        assertFailsWith<IllegalArgumentException> { boundedSliderValue(2f, Float.NEGATIVE_INFINITY..10f) }
        assertFailsWith<IllegalArgumentException> { boundedSliderValue(2f, 10f..0f) }
    }
}
