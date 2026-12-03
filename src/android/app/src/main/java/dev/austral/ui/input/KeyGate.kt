// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.input

/**
 * Una acción de botón ocurre al soltarlo, solo si antes se presionó en esta misma pantalla
 * y Android no canceló la pulsación. Evita que un botón soltado al cerrar otra pantalla
 * (por ejemplo la intro) dispare algo aquí.
 */
class KeyGate {
    private val down = HashSet<Int>()

    fun press(code: Int) {
        down.add(code)
    }

    fun release(code: Int, canceled: Boolean): Boolean = down.remove(code) && !canceled
}
