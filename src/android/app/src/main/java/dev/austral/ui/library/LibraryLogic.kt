// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.library

/** Qué hace el botón A en la biblioteca. */
enum class PrimaryAction { Play, AddFolder, None }

fun primaryAction(hasGames: Boolean, reloading: Boolean): PrimaryAction = when {
    hasGames -> PrimaryAction.Play
    reloading -> PrimaryAction.None
    else -> PrimaryAction.AddFolder
}

/** Pantallas angostas (vertical o pantalla dividida) usan el diseño compacto. */
fun isCompact(widthDp: Float): Boolean = widthDp < 600f
