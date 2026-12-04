package com.iquji.mobile.community.component.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CollectionControlsTest {
    @Test
    fun searchMatchesLabelsAndDescriptionsWithoutChangingSelection() {
        val options = listOf(IqujiChoice("a", "Design", "Drawing"), IqujiChoice("b", "Audio"))
        val search = IqujiChoiceSearch("draw", {}, "Search")
        assertEquals(listOf(options.first()), filterChoices(options, search))
        assertEquals(listOf(options.last()), filterChoices(options, search.copy(query = "AUDIO")))
        assertEquals(options, filterChoices(options, search.copy(query = "  ")))
    }

    @Test
    fun selectionPreservesHiddenValuesAndDisabledOptions() {
        val old = setOf("hidden")
        val choice = IqujiChoice("active", "Active")
        val updated = selectedKeys(old, choice, true)
        assertEquals(setOf("hidden", "active"), updated)
        assertEquals(updated, selectedKeys(updated, choice.copy(enabled = false), false))
        assertEquals(old, selectedKeys(updated, choice, false))
    }

    @Test
    fun paginationHandlesEmptyClampedAndLargeInputs() {
        assertEquals(IqujiPageInfo(0, 0, 0, 0), pageInfo(1, 10, 0))
        assertEquals(IqujiPageInfo(2, 2, 11, 11), pageInfo(5, 10, 11))
        assertEquals(IqujiPageInfo(1, 1, 1, Int.MAX_VALUE.toLong()), pageInfo(0, Int.MAX_VALUE, Int.MAX_VALUE))
        assertFailsWith<IllegalArgumentException> { pageInfo(1, 0, 2) }
    }
}
