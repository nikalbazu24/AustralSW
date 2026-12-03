// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.theme

import android.content.SharedPreferences

/** Almacén mínimo de texto, para poder probar sin Android. */
interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}

class SharedPrefsStore(private val prefs: SharedPreferences) : KeyValueStore {
    override fun getString(key: String): String? = prefs.getString(key, null)
    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }
}

inline fun <reified E : Enum<E>> enumOr(name: String?, default: E): E =
    enumValues<E>().firstOrNull { it.name == name } ?: default

/** Preferencias de apariencia de Austral. */
class ThemePrefs(private val store: KeyValueStore) {
    var theme: AustralThemeId
        get() = enumOr(store.getString(KEY_THEME), AustralThemeId.Aurora)
        set(value) = store.putString(KEY_THEME, value.name)

    var animLevel: AnimLevel
        get() = enumOr(store.getString(KEY_ANIM), AnimLevel.Full)
        set(value) = store.putString(KEY_ANIM, value.name)

    var libraryView: LibraryView
        get() = enumOr(store.getString(KEY_VIEW), LibraryView.Grid)
        set(value) = store.putString(KEY_VIEW, value.name)

    companion object {
        const val KEY_THEME = "austral_theme"
        const val KEY_ANIM = "austral_anim_level"
        const val KEY_VIEW = "austral_library_view"
    }
}

/** El fondo animado solo corre con animaciones completas y si Android no las apagó. */
fun ambientEnabled(level: AnimLevel, systemAnimScale: Float): Boolean =
    level == AnimLevel.Full && systemAnimScale > 0f

/** Cualquier movimiento (intro, transiciones) se apaga con Off o si Android las apagó. */
fun motionEnabled(level: AnimLevel, systemAnimScale: Float): Boolean =
    level != AnimLevel.Off && systemAnimScale > 0f
