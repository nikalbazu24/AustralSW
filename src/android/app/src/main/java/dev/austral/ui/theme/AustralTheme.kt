// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.preference.PreferenceManager
import org.yuzu.yuzu_emu.R

/** Colores listos para Compose. */
data class AustralColors(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val accentInk: Color,
    val line: Color,
    val ring: Color,
    val veil: Color,
    val covers: List<Color>,
    val isDark: Boolean
)

fun PaletteTokens.toColors() = AustralColors(
    bg = Color(bg), surface = Color(surface), surface2 = Color(surface2), ink = Color(ink),
    muted = Color(muted), accent = Color(accent), accentInk = Color(accentInk), line = Color(line),
    ring = Color(ring), veil = Color(veil), covers = covers.map { Color(it) }, isDark = isDark
)

/** Tipografías: títulos y texto de cada tema. */
data class AustralType(val display: FontFamily, val body: FontFamily)

@OptIn(ExperimentalTextApi::class)
private fun family(res: Int, width: Float? = null): FontFamily {
    fun f(weight: Int) = Font(
        res,
        FontWeight(weight),
        variationSettings = if (width == null) {
            FontVariation.Settings(FontVariation.weight(weight))
        } else {
            FontVariation.Settings(FontVariation.weight(weight), FontVariation.width(width))
        }
    )
    return FontFamily(f(400), f(600), f(700), f(800))
}

private val bricolage by lazy { family(R.font.bricolage_grotesque) }
private val syne by lazy { family(R.font.syne) }
private val manrope by lazy { family(R.font.manrope) }
private val archivo by lazy { family(R.font.archivo) }
private val archivoWide by lazy { family(R.font.archivo, width = 125f) }

fun typeFor(id: AustralThemeId): AustralType = when (id) {
    AustralThemeId.Glaciar -> AustralType(display = bricolage, body = bricolage)
    AustralThemeId.Aurora -> AustralType(display = syne, body = manrope)
    AustralThemeId.Cordillera -> AustralType(display = archivoWide, body = archivo)
}

/** Estado de apariencia compartido por toda la app; cada cambio se guarda. */
class AustralUi(private val prefs: ThemePrefs) {
    var theme by mutableStateOf(prefs.theme)
        private set
    var animLevel by mutableStateOf(prefs.animLevel)
        private set
    var libraryView by mutableStateOf(prefs.libraryView)
        private set

    fun updateTheme(value: AustralThemeId) { theme = value; prefs.theme = value }
    fun updateAnimLevel(value: AnimLevel) { animLevel = value; prefs.animLevel = value }
    fun updateLibraryView(value: LibraryView) { libraryView = value; prefs.libraryView = value }

    fun cycleTheme() {
        val all = AustralThemeId.values()
        updateTheme(all[(theme.ordinal + 1) % all.size])
    }

    companion object {
        @Volatile private var instance: AustralUi? = null

        fun get(context: Context): AustralUi = instance ?: synchronized(this) {
            instance ?: AustralUi(
                ThemePrefs(SharedPrefsStore(PreferenceManager.getDefaultSharedPreferences(context.applicationContext)))
            ).also { instance = it }
        }
    }
}

/** Todo lo que una pantalla de Austral necesita para dibujarse. */
data class AustralLook(
    val ui: AustralUi,
    val colors: AustralColors,
    val type: AustralType,
    val ambient: Boolean,
    val motion: Boolean
)

val LocalAustral = staticCompositionLocalOf<AustralLook> { error("Falta AustralTheme") }

fun systemAnimScale(context: Context): Float = try {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
} catch (e: Exception) {
    1f
}

@Composable
fun AustralTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val ui = remember { AustralUi.get(context) }
    val scale = remember { systemAnimScale(context) }
    val look = AustralLook(
        ui = ui,
        colors = paletteFor(ui.theme).toColors(),
        type = typeFor(ui.theme),
        ambient = ambientEnabled(ui.animLevel, scale),
        motion = motionEnabled(ui.animLevel, scale)
    )
    CompositionLocalProvider(LocalAustral provides look, content = content)
}
