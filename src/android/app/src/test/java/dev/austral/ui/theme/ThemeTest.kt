// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTest {
    private class MemStore : KeyValueStore {
        val map = HashMap<String, String>()
        override fun getString(key: String) = map[key]
        override fun putString(key: String, value: String) { map[key] = value }
    }

    @Test
    fun paletteMatchesApprovedMockup() {
        assertEquals(0xFF121A3E, paletteFor(AustralThemeId.Aurora).bg)
        assertEquals(0xFF0B6F95, paletteFor(AustralThemeId.Glaciar).accent)
        assertEquals(0xFFF2A541, paletteFor(AustralThemeId.Cordillera).accent)
        AustralThemeId.values().forEach { assertEquals(8, paletteFor(it).covers.size) }
    }

    @Test
    fun prefsDefaultsAreAuroraFullGrid() {
        val p = ThemePrefs(MemStore())
        assertEquals(AustralThemeId.Aurora, p.theme)
        assertEquals(AnimLevel.Full, p.animLevel)
        assertEquals(LibraryView.Grid, p.libraryView)
    }

    @Test
    fun prefsPersistAndIgnoreInvalidValues() {
        val store = MemStore()
        val p = ThemePrefs(store)
        p.theme = AustralThemeId.Cordillera
        p.libraryView = LibraryView.Shelf
        assertEquals(AustralThemeId.Cordillera, ThemePrefs(store).theme)
        assertEquals(LibraryView.Shelf, ThemePrefs(store).libraryView)
        store.map[ThemePrefs.KEY_THEME] = "Volcán"
        assertEquals(AustralThemeId.Aurora, ThemePrefs(store).theme)
    }

    @Test
    fun ambientAndMotionRespectLevelAndSystemScale() {
        assertTrue(ambientEnabled(AnimLevel.Full, 1f))
        assertFalse(ambientEnabled(AnimLevel.Reduced, 1f))
        assertFalse(ambientEnabled(AnimLevel.Off, 1f))
        assertFalse(ambientEnabled(AnimLevel.Full, 0f))
        assertTrue(motionEnabled(AnimLevel.Reduced, 1f))
        assertFalse(motionEnabled(AnimLevel.Off, 1f))
        assertFalse(motionEnabled(AnimLevel.Full, 0f))
    }

    @Test
    fun coverColorIsStablePerGame() {
        val p = paletteFor(AustralThemeId.Aurora)
        assertEquals(coverColorFor(p, "juego-a"), coverColorFor(p, "juego-a"))
        assertTrue(p.covers.contains(coverColorFor(p, "otro")))
    }
}
