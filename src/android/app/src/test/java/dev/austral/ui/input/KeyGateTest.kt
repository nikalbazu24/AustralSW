// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.input

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyGateTest {
    @Test
    fun upWithoutDownDoesNothing() {
        assertFalse(KeyGate().release(96, canceled = false))
    }

    @Test
    fun downThenUpFiresOnce() {
        val g = KeyGate()
        g.press(96)
        assertTrue(g.release(96, canceled = false))
        assertFalse(g.release(96, canceled = false))
    }

    @Test
    fun canceledUpDoesNotFire() {
        val g = KeyGate()
        g.press(23)
        assertFalse(g.release(23, canceled = true))
    }

    @Test
    fun keysAreTrackedSeparately() {
        val g = KeyGate()
        g.press(96)
        assertFalse(g.release(99, canceled = false))
        assertTrue(g.release(96, canceled = false))
    }
}
