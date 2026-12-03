// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.theme

/** Las tres identidades de Austral. Aurora es la de fábrica. */
enum class AustralThemeId(val label: String) {
    Glaciar("Glaciar"),
    Aurora("Aurora"),
    Cordillera("Cordillera")
}

/** Cuánto movimiento muestra la interfaz. */
enum class AnimLevel { Full, Reduced, Off }

/** Formas de ver la biblioteca. */
enum class LibraryView(val label: String) {
    Grid("Cuadrícula"),
    List("Lista"),
    Shelf("Estante")
}

/** Colores de un tema como ARGB (0xAARRGGBB), tal como en el boceto aprobado. */
data class PaletteTokens(
    val bg: Long,
    val surface: Long,
    val surface2: Long,
    val ink: Long,
    val muted: Long,
    val accent: Long,
    val accentInk: Long,
    val line: Long,
    val ring: Long,
    val veil: Long,
    val covers: List<Long>,
    val isDark: Boolean
)

fun paletteFor(id: AustralThemeId): PaletteTokens = when (id) {
    AustralThemeId.Glaciar -> PaletteTokens(
        bg = 0xFFE3ECF1, surface = 0xFFF7FAFC, surface2 = 0xFFD3E1E8, ink = 0xFF0F2A3D,
        muted = 0xFF4A6274, accent = 0xFF0B6F95, accentInk = 0xFFFFFFFF, line = 0xFFC2D3DD,
        ring = 0xFF0B6F95, veil = 0x73E3ECF1,
        covers = listOf(0xFF0F4C6E, 0xFF2D7FA3, 0xFF7DB9CF, 0xFF18394F, 0xFF4F94B0, 0xFFA9CFDD, 0xFF225F80, 0xFF5E7C8F),
        isDark = false
    )
    AustralThemeId.Aurora -> PaletteTokens(
        bg = 0xFF121A3E, surface = 0xFF1B2453, surface2 = 0xFF232D63, ink = 0xFFEEF0FF,
        muted = 0xFFAAB1DC, accent = 0xFF5BF0A8, accentInk = 0xFF062A1B, line = 0xFF2E3878,
        ring = 0xFF5BF0A8, veil = 0x800A0E24,
        covers = listOf(0xFF2E3C8C, 0xFF6A3FA0, 0xFF1F6E78, 0xFF8A3F7E, 0xFF3B4FB0, 0xFF21806A, 0xFF5A2E8E, 0xFF2A5A9C),
        isDark = true
    )
    AustralThemeId.Cordillera -> PaletteTokens(
        bg = 0xFF262A30, surface = 0xFF30353D, surface2 = 0xFF383E47, ink = 0xFFF3F1EC,
        muted = 0xFFB5BAC2, accent = 0xFFF2A541, accentInk = 0xFF2A1A02, line = 0xFF454B55,
        ring = 0xFFF2A541, veil = 0x8014161A,
        covers = listOf(0xFF5C4A3A, 0xFF3E5A55, 0xFF6E5C3E, 0xFF44505E, 0xFF7A4E3A, 0xFF4E5E44, 0xFF5E4A5A, 0xFF3A4A5E),
        isDark = true
    )
}

/** Color de portada de reemplazo, estable para cada juego. */
fun coverColorFor(palette: PaletteTokens, key: String): Long =
    palette.covers[Math.floorMod(key.hashCode(), palette.covers.size)]
