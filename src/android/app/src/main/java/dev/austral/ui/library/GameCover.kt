// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.library

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.austral.ui.theme.LocalAustral
import kotlinx.coroutines.CancellationException
import org.yuzu.yuzu_emu.model.Game

/** Portada del juego: su ícono real o, si no hay, el color del tema con una cordillera. */
@Composable
fun GameCover(game: Game, shape: Shape, modifier: Modifier = Modifier, sheen: Boolean = false) {
    val look = LocalAustral.current
    val icon by produceState<ImageBitmap?>(initialValue = CoverCache.peek(game)?.asImageBitmap(), game.path, game.version) {
        if (value == null) {
            value = try {
                CoverCache.load(game)?.asImageBitmap()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
        }
    }
    val fallback = look.colors.covers[Math.floorMod(game.path.hashCode(), look.colors.covers.size)]
    Box(modifier.clip(shape).background(fallback)) {
        val bmp = icon
        if (bmp != null) {
            Image(bmp, contentDescription = game.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Canvas(Modifier.fillMaxSize().semantics { contentDescription = game.title }) {
                val w = size.width
                val h = size.height
                val p = Path().apply {
                    moveTo(0f, h); lineTo(w * 0.30f, h * 0.62f); lineTo(w * 0.47f, h * 0.80f)
                    lineTo(w * 0.64f, h * 0.56f); lineTo(w, h); close()
                }
                drawPath(p, Color.White.copy(alpha = 0.16f))
            }
        }
        if (sheen && look.ambient) Sheen()
    }
}

@Composable
private fun Sheen() {
    val t by rememberInfiniteTransition(label = "sheen").animateFloat(
        0f, 1f, infiniteRepeatable(tween(5_500, easing = LinearEasing), RepeatMode.Restart), label = "s"
    )
    Canvas(Modifier.fillMaxSize()) {
        if (t < 0.7f) return@Canvas
        val q = (t - 0.7f) / 0.3f
        val bw = size.width * 0.4f
        val x = -1.6f * bw + q * 4.2f * bw
        drawRect(
            Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0f), Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0f)), startX = x, endX = x + bw),
            topLeft = Offset(x, 0f),
            size = Size(bw, size.height)
        )
    }
}
