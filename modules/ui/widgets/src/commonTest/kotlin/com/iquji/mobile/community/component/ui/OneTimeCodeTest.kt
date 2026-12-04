package com.iquji.mobile.community.component.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OneTimeCodeTest {
    @Test
    fun editingAndPastingUseTheSameDigitLimit() {
        assertEquals("1234", codeDigits("1 2-345", 4))
        assertEquals("١٢", codeDigits("١٢", 6))
        assertEquals("", codeDigits("", 4))
        assertFailsWith<IllegalArgumentException> { codeDigits("1", 0) }
    }
}
