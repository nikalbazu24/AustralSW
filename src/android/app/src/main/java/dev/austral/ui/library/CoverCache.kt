// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.library

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.yuzu.yuzu_emu.model.Game
import org.yuzu.yuzu_emu.utils.GameMetadata

/**
 * Íconos de juegos para Austral. A diferencia del cargador de Eden, un juego sin ícono
 * devuelve null (y Austral dibuja su portada del tema) en vez de una imagen de consola.
 * Guarda hasta 32 MB en memoria para que las portadas no parpadeen al desplazarse.
 */
object CoverCache {
    private val cache = object : LruCache<String, Bitmap>(32 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    private val missing = HashSet<String>()

    private fun key(game: Game) = "${game.path}|${game.version}"

    fun peek(game: Game): Bitmap? = cache.get(key(game))

    fun isMissing(game: Game): Boolean = synchronized(missing) { missing.contains(key(game)) }

    suspend fun load(game: Game): Bitmap? {
        val k = key(game)
        cache.get(k)?.let { return it }
        if (isMissing(game)) return null
        val bmp = withContext(Dispatchers.IO) {
            val data = GameMetadata.getIcon(game.path)
            if (data.isEmpty()) null else BitmapFactory.decodeByteArray(data, 0, data.size)
        }
        if (bmp == null) synchronized(missing) { missing.add(k) } else cache.put(k, bmp)
        return bmp
    }
}
