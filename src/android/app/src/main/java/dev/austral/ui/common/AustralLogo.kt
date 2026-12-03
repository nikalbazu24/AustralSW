// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Logo de Austral: cordillera y arco austral, en una grilla de 30 x 30.
 * [progress] dibuja los trazos de 0 a 1 (la cordillera primero, el arco después).
 */
@Composable
fun AustralLogo(color: Color, modifier: Modifier = Modifier, progress: Float = 1f) {
    Canvas(modifier) {
        val k = size.minDimension / 30f
        val ridge = Path().apply {
            moveTo(3f * k, 24f * k); lineTo(12f * k, 9f * k); lineTo(17f * k, 17f * k)
            lineTo(21f * k, 12f * k); lineTo(27f * k, 24f * k); close()
        }
        val arc = Path().apply { moveTo(5f * k, 6f * k); quadraticBezierTo(15f * k, 1f * k, 25f * k, 6f * k) }
        val ridgeP = (progress / 0.7f).coerceIn(0f, 1f)
        val arcP = ((progress - 0.45f) / 0.55f).coerceIn(0f, 1f)
        drawPath(partial(ridge, ridgeP), color, style = Stroke(width = 2.4f * k, join = StrokeJoin.Round, cap = StrokeCap.Round))
        drawPath(partial(arc, arcP), color.copy(alpha = 0.7f), style = Stroke(width = 1.6f * k, cap = StrokeCap.Round))
    }
}

private fun partial(path: Path, fraction: Float): Path {
    if (fraction >= 1f) return path
    val out = Path()
    if (fraction <= 0f) return out
    val m = PathMeasure()
    m.setPath(path, false)
    m.getSegment(0f, m.length * fraction, out, true)
    return out
}
