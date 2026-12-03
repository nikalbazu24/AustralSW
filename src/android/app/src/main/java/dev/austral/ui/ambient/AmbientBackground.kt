// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.ambient

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import dev.austral.ui.theme.AustralThemeId
import dev.austral.ui.theme.LocalAustral
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Fondo animado de cada tema. Solo usa traslación, escala y transparencia,
 * y se lee el reloj dentro del dibujo: no recompone la pantalla en cada cuadro.
 * Con animate = false se dibuja una sola vez, quieto.
 */
@Composable
fun AmbientBackground(theme: AustralThemeId, animate: Boolean, modifier: Modifier = Modifier) {
    val colors = LocalAustral.current.colors
    Box(modifier.fillMaxSize().background(colors.bg)) {
        when (theme) {
            AustralThemeId.Aurora -> AuroraLayer(animate)
            AustralThemeId.Glaciar -> GlaciarLayer(animate)
            AustralThemeId.Cordillera -> CordilleraLayer(animate)
        }
    }
}

@Composable
private fun loop(animate: Boolean, periodMs: Int, reverse: Boolean, still: Float): State<Float> {
    if (!animate) return remember { mutableFloatStateOf(still) }
    val transition = rememberInfiniteTransition(label = "ambient")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(periodMs, easing = if (reverse) FastOutSlowInEasing else LinearEasing),
            repeatMode = if (reverse) RepeatMode.Reverse else RepeatMode.Restart
        ),
        label = "t"
    )
}

private val base = Size(960f, 540f)
private fun DrawScope.sx(v: Float) = v * size.width / base.width
private fun DrawScope.sy(v: Float) = v * size.height / base.height

// ---------- Aurora ----------
private class Star(val x: Float, val y: Float, val r: Float, val phase: Float)

@Composable
private fun AuroraLayer(animate: Boolean) {
    val band1 = loop(animate, 26_000, reverse = true, still = 0.5f)
    val band2 = loop(animate, 38_000, reverse = true, still = 0.5f)
    val twinkle = loop(animate, 6_000, reverse = false, still = 0.3f)
    val stars = remember {
        val r = Random(7)
        List(28) { Star(r.nextFloat(), r.nextFloat() * 0.6f, listOf(0.8f, 1.1f, 1.5f)[r.nextInt(3)], r.nextFloat()) }
    }
    val green = Color(0xFF5BF0A8)
    val violet = Color(0xFFB57BFF)
    val blue = Color(0xFF78AAFF)
    Canvas(Modifier.fillMaxSize()) {
        stars.forEach { s ->
            val a = 0.25f + 0.65f * (0.5f + 0.5f * sin(2.0 * PI * (twinkle.value + s.phase)).toFloat())
            drawCircle(Color.White.copy(alpha = a), radius = s.r * density, center = Offset(s.x * size.width, s.y * size.height))
        }
        val w = size.width
        val shift1 = (-0.12f + 0.24f * band1.value) * w
        withTransform({
            translate(left = shift1)
            scale(scaleX = 1f, scaleY = 1f + 0.25f * band1.value, pivot = Offset(w / 2f, 0f))
        }) {
            drawOval(
                brush = Brush.horizontalGradient(
                    0f to green.copy(alpha = 0f), 0.18f to green.copy(alpha = 0.32f), 0.36f to violet.copy(alpha = 0.30f),
                    0.54f to green.copy(alpha = 0.26f), 0.72f to blue.copy(alpha = 0.24f), 1f to green.copy(alpha = 0f),
                    startX = -0.5f * w, endX = 1.5f * w
                ),
                topLeft = Offset(-0.5f * w, sy(-120f)),
                size = Size(2f * w, sy(220f))
            )
        }
        val shift2 = (0.10f - 0.20f * band2.value) * w
        withTransform({
            translate(left = shift2)
            scale(scaleX = 1f, scaleY = 1.2f - 0.3f * band2.value, pivot = Offset(w / 2f, 0f))
        }) {
            drawOval(
                brush = Brush.horizontalGradient(
                    0f to violet.copy(alpha = 0f), 0.3f to violet.copy(alpha = 0.18f), 0.6f to green.copy(alpha = 0.14f), 1f to violet.copy(alpha = 0f),
                    startX = -0.6f * w, endX = 1.6f * w
                ),
                topLeft = Offset(-0.6f * w, sy(-40f)),
                size = Size(2.2f * w, sy(160f))
            )
        }
    }
}

// ---------- Glaciar ----------
private class Flake(val x: Float, val r: Float, val speed: Float, val offset: Float)

private val shards = listOf(
    listOf(60f to 90f, 140f to 150f, 50f to 170f, 110f to 80f),
    listOf(780f to 60f, 870f to 120f, 800f to 140f, 850f to 50f),
    listOf(650f to 430f, 740f to 500f, 680f to 520f, 760f to 440f),
    listOf(120f to 410f, 210f to 480f, 130f to 500f, 190f to 420f),
    listOf(440f to 10f, 530f to 70f, 460f to 85f, 520f to 20f)
)

@Composable
private fun GlaciarLayer(animate: Boolean) {
    val drift = loop(animate, 40_000, reverse = true, still = 0.5f)
    val fall = loop(animate, 18_000, reverse = false, still = 0.4f)
    val glint = loop(animate, 18_000, reverse = false, still = 0f)
    val flakes = remember {
        val r = Random(11)
        List(16) { Flake(r.nextFloat(), listOf(1.5f, 2f, 2.6f)[r.nextInt(3)], 18f / (9f + r.nextFloat() * 9f), r.nextFloat()) }
    }
    val shardStroke = Color(0xFFBFD6E2)
    Canvas(Modifier.fillMaxSize()) {
        translate(left = sx(-24f + 48f * drift.value), top = sy(8f - 16f * drift.value)) {
            shards.forEach { pts ->
                val p = Path().apply {
                    moveTo(sx(pts[0].first), sy(pts[0].second))
                    pts.drop(1).forEach { lineTo(sx(it.first), sy(it.second)) }
                    close()
                }
                drawPath(p, Color.White.copy(alpha = 0.45f))
                drawPath(p, shardStroke, style = Stroke(width = density))
            }
        }
        flakes.forEach { f ->
            val prog = (fall.value * f.speed + f.offset) % 1f
            val y = -20f * density + prog * (size.height + 40f * density)
            val x = f.x * size.width + prog * 30f * density
            drawCircle(Color.White.copy(alpha = 0.9f), radius = f.r * density, center = Offset(x, y))
        }
        if (glint.value > 0.6f) {
            val q = (glint.value - 0.6f) / 0.4f
            val bandW = 0.3f * size.width
            val x = -1.2f * bandW + q * 5.4f * bandW
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.White.copy(alpha = 0f), Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0f)),
                    startX = x, endX = x + bandW
                ),
                topLeft = Offset(x, 0f),
                size = Size(bandW, size.height)
            )
        }
    }
}

// ---------- Cordillera ----------
@Composable
private fun CordilleraLayer(animate: Boolean) {
    val sway = loop(animate, 60_000, reverse = true, still = 0.5f)
    val mist1 = loop(animate, 48_000, reverse = false, still = 0.3f)
    val mist2 = loop(animate, 70_000, reverse = false, still = 0.7f)
    val reveal = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(animate) {
        if (animate) reveal.animateTo(1f, tween(2_400)) else reveal.snapTo(1f)
    }
    val contour = Color(0xFF353B44)
    val ridge = Color(0xFF2B3036)
    val snow = Color(0xFF4A5059)
    val fog = Color(0xFFF3F1EC)
    val lichen = Color(0xFFF2A541)
    Canvas(Modifier.fillMaxSize()) {
        clipRect(right = size.width * reveal.value) {
            translate(left = sx(-40f + 80f * sway.value)) {
                var y = 70f
                while (y < 560f) {
                    val p = Path().apply {
                        moveTo(sx(-80f), sy(y))
                        cubicTo(sx(160f), sy(y - 40f), sx(320f), sy(y + 50f), sx(520f), sy(y - 10f))
                        cubicTo(sx(720f), sy(y - 70f), sx(860f), sy(y + 40f), sx(1040f), sy(y - 20f))
                    }
                    drawPath(p, contour, style = Stroke(width = 1.2f * density))
                    y += 46f
                }
            }
        }
        val ridgePts = listOf(0f to 470f, 90f to 430f, 170f to 455f, 260f to 395f, 340f to 440f, 430f to 385f, 520f to 432f,
            600f to 400f, 700f to 450f, 790f to 410f, 880f to 445f, 960f to 420f)
        val ridgePath = Path().apply {
            moveTo(0f, size.height)
            ridgePts.forEach { lineTo(sx(it.first), sy(it.second)) }
            lineTo(size.width, size.height)
            close()
        }
        drawPath(ridgePath, ridge)
        listOf(listOf(240f to 410f, 260f to 395f, 280f to 408f), listOf(415f to 395f, 430f to 385f, 446f to 396f)).forEach { cap ->
            drawPath(Path().apply { moveTo(sx(cap[0].first), sy(cap[0].second)); lineTo(sx(cap[1].first), sy(cap[1].second)); lineTo(sx(cap[2].first), sy(cap[2].second)); close() }, snow)
        }
        fun mist(t: Float, widthFrac: Float, top: Float, h: Float, color: Color, alpha: Float) {
            val mw = widthFrac * size.width
            val x = -0.4f * size.width + t * 2.6f * mw
            drawOval(
                brush = Brush.horizontalGradient(listOf(color.copy(alpha = 0f), color.copy(alpha = alpha), color.copy(alpha = 0f)), startX = x, endX = x + mw),
                topLeft = Offset(x, sy(top)),
                size = Size(mw, sy(h))
            )
        }
        mist(mist1.value, 0.7f, 300f, 90f, fog, 0.07f)
        mist((mist2.value + 0.43f) % 1f, 0.55f, 150f, 70f, lichen, 0.06f)
    }
}
