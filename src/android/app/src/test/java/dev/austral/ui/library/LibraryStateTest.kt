// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.library

import dev.austral.ui.theme.LibraryView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LibraryStateTest {
    private fun items(n: Int) = List(n) { LibraryItem("k$it", "Juego $it", 0, 0) }

    @Test
    fun moveWrapsAround() {
        val s = LibraryState(items(3), focus = 2)
        assertEquals(0, s.move(1).focus)
        assertEquals(2, LibraryState(items(3), focus = 0).move(-1).focus)
    }

    @Test
    fun emptyLibraryDoesNotCrash() {
        val s = LibraryState(emptyList())
        assertEquals(0, s.move(1).focus)
        assertEquals(0, s.select(5).focus)
        assertNull(s.focused)
    }

    @Test
    fun cycleViewGoesGridListShelf() {
        val s = LibraryState(items(1))
        assertEquals(LibraryView.List, s.cycleView(1).view)
        assertEquals(LibraryView.Shelf, s.cycleView(1).cycleView(1).view)
        assertEquals(LibraryView.Grid, s.cycleView(1).cycleView(1).cycleView(1).view)
        assertEquals(LibraryView.Shelf, s.cycleView(-1).view)
    }

    @Test
    fun keepsSelectionWhenListChanges() {
        val s = LibraryState(items(4), focus = 2)
        val reordered = listOf(items(4)[2], items(4)[0], items(4)[1])
        assertEquals(0, s.withItems(reordered).focus)
        assertEquals(1, LibraryState(items(4), focus = 3).withItems(items(2)).focus)
    }

    @Test
    fun formatsPlayTime() {
        assertEquals("0 h", formatPlayTime(0))
        assertEquals("45 min", formatPlayTime(2_700))
        assertEquals("42 h", formatPlayTime(151_200))
    }

    @Test
    fun formatsLastPlayed() {
        val now = 100L * 86_400_000L
        assertEquals("Nunca", formatLastPlayed(0, now))
        assertEquals("Hoy", formatLastPlayed(now - 3_600_000L, now))
        assertEquals("Ayer", formatLastPlayed(now - 86_400_000L, now))
        assertEquals("Hace 3 días", formatLastPlayed(now - 3 * 86_400_000L, now))
        assertEquals("Hace 2 semanas", formatLastPlayed(now - 15 * 86_400_000L, now))
        assertEquals("Hace 3 meses", formatLastPlayed(now - 95 * 86_400_000L, now))
    }
}
