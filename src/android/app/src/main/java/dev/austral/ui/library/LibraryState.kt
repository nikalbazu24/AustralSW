// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.library

import dev.austral.ui.theme.LibraryView

/** Lo que la biblioteca necesita saber de cada juego. */
data class LibraryItem(
    val key: String,
    val title: String,
    val playSeconds: Long,
    val lastPlayedMillis: Long
)

/** Selección y vista de la biblioteca. La selección da la vuelta en los extremos. */
data class LibraryState(
    val items: List<LibraryItem>,
    val focus: Int = 0,
    val view: LibraryView = LibraryView.Grid
) {
    val focused: LibraryItem? get() = items.getOrNull(focus)

    fun move(delta: Int): LibraryState =
        if (items.isEmpty()) copy(focus = 0) else copy(focus = Math.floorMod(focus + delta, items.size))

    fun select(index: Int): LibraryState =
        if (items.isEmpty()) copy(focus = 0) else copy(focus = index.coerceIn(0, items.size - 1))

    fun cycleView(dir: Int): LibraryState {
        val all = LibraryView.values()
        return copy(view = all[Math.floorMod(view.ordinal + dir, all.size)])
    }

    /** Selecciona el juego con esa clave, si existe. */
    fun withFocusKey(key: String?): LibraryState {
        val idx = if (key == null) -1 else items.indexOfFirst { it.key == key }
        return if (idx >= 0) copy(focus = idx) else this
    }

    /** Mantiene seleccionado el mismo juego cuando la lista cambia. */
    fun withItems(newItems: List<LibraryItem>): LibraryState {
        val key = focused?.key
        val idx = newItems.indexOfFirst { it.key == key }
        return copy(items = newItems, focus = if (idx >= 0) idx else focus.coerceIn(0, maxOf(0, newItems.size - 1)))
    }
}

fun formatPlayTime(seconds: Long): String = when {
    seconds <= 0L -> "0 h"
    seconds < 3_600L -> "${seconds / 60} min"
    else -> "${seconds / 3_600} h"
}

private const val DAY = 86_400_000L

fun formatLastPlayed(millis: Long, now: Long): String {
    if (millis <= 0L) return "Nunca"
    val days = ((now - millis) / DAY).coerceAtLeast(0L)
    return when {
        days == 0L -> "Hoy"
        days == 1L -> "Ayer"
        days < 7L -> "Hace $days días"
        days < 14L -> "Hace 1 semana"
        days < 30L -> "Hace ${days / 7} semanas"
        days < 60L -> "Hace 1 mes"
        else -> "Hace ${days / 30} meses"
    }
}
