package com.iquji.mobile.community.component.blur

import kotlin.test.Test
import kotlin.test.assertEquals

class BackdropCoordinatorTest {
    @Test
    fun acquireAndReleaseClampSafelyAtZero() {
        val coordinator = ModalBlurCoordinator()
        assertEquals(0, coordinator.activeModalCount)
        coordinator.release()
        assertEquals(0, coordinator.activeModalCount)
        coordinator.acquire()
        coordinator.acquire()
        assertEquals(2, coordinator.activeModalCount)
        coordinator.release()
        assertEquals(1, coordinator.activeModalCount)
        coordinator.release()
        assertEquals(0, coordinator.activeModalCount)
    }
}
