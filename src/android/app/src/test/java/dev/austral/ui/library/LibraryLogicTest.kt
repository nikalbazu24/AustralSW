// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryLogicTest {
    private fun items(n: Int) = List(n) { LibraryItem("k$it", "Juego $it", 0, 0) }

    @Test
    fun restoresSelectionByKey() {
        assertEquals(37, LibraryState(items(50)).withFocusKey("k37").focus)
        assertEquals(0, LibraryState(items(5)).withFocusKey("no-existe").focus)
        assertEquals(0, LibraryState(items(5)).withFocusKey(null).focus)
    }

    @Test
    fun aButtonAddsFolderWhenLibraryIsEmpty() {
        assertEquals(PrimaryAction.Play, primaryAction(hasGames = true, reloading = false))
        assertEquals(PrimaryAction.AddFolder, primaryAction(hasGames = false, reloading = false))
        assertEquals(PrimaryAction.None, primaryAction(hasGames = false, reloading = true))
    }

    @Test
    fun compactBelow600dp() {
        assertTrue(isCompact(411f))
        assertTrue(isCompact(599f))
        assertFalse(isCompact(600f))
        assertFalse(isCompact(960f))
    }
}
