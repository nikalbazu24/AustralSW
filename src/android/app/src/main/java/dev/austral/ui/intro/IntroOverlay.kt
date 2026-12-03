// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.intro

import android.view.KeyEvent as AndroidKeyEvent
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.austral.ui.ambient.AmbientBackground
import dev.austral.ui.common.AustralLogo
import dev.austral.ui.theme.AustralTheme
import dev.austral.ui.theme.LocalAustral
import kotlinx.coroutines.async
import kotlinx.coroutines.delay

/** Muestra la intro sobre toda la actividad y la quita al terminar. */
object IntroHost {
    fun attach(activity: ComponentActivity) {
        val view = ComposeView(activity)
        view.setContent {
            AustralTheme {
                IntroOverlay(onDone = { (view.parent as? ViewGroup)?.removeView(view) })
            }
        }
        activity.addContentView(view, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    }
}

/**
 * Intro: el logo se dibuja (1,3 s), aparece "Austral" (1,1 s), el lema (1,5 s) y "Empezar" (2 s).
 * Se cierra con un toque, con A / Enter, o sola a los 4,5 s. Sin animaciones se salta.
 */
@Composable
fun IntroOverlay(onDone: () -> Unit) {
    val look = LocalAustral.current
    val c = look.colors
    if (!look.motion) {
        LaunchedEffect(Unit) { onDone() }
        return
    }
    val logo = remember { Animatable(0f) }
    val word = remember { Animatable(0f) }
    val tagline = remember { Animatable(0f) }
    val cta = remember { Animatable(0f) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focus.requestFocus()
        val a = async { logo.animateTo(1f, tween(1_300)) }
        val b = async { delay(1_100); word.animateTo(1f, tween(700)) }
        val d = async { delay(1_500); tagline.animateTo(1f, tween(700)) }
        val e = async { delay(2_000); cta.animateTo(1f, tween(600)) }
        a.await(); b.await(); d.await(); e.await()
        delay(2_000)
        onDone()
    }
    Box(
        Modifier
            .fillMaxSize()
            .focusRequester(focus)
            .focusable()
            .onKeyEvent {
                val code = it.nativeKeyEvent.keyCode
                val handled = code == AndroidKeyEvent.KEYCODE_BUTTON_A || code == AndroidKeyEvent.KEYCODE_ENTER ||
                    code == AndroidKeyEvent.KEYCODE_DPAD_CENTER || code == AndroidKeyEvent.KEYCODE_BUTTON_START
                // Se consume también la pulsación (KeyDown): así Android no genera un "centro" de respaldo
                // que la biblioteca podría tomar como "jugar" al quitar la intro.
                if (handled && it.type == KeyEventType.KeyUp) onDone()
                handled
            }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button) { onDone() }
    ) {
        AmbientBackground(theme = look.ui.theme, animate = look.ambient)
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AustralLogo(color = c.accent, modifier = Modifier.size(112.dp), progress = logo.value)
            Spacer(Modifier.height(16.dp))
            BasicText(
                "Austral",
                Modifier.graphicsLayer { alpha = word.value; translationY = (1f - word.value) * 8.dp.toPx() },
                style = TextStyle(color = c.ink, fontFamily = look.type.display, fontWeight = FontWeight.ExtraBold, fontSize = 60.sp)
            )
            Spacer(Modifier.height(10.dp))
            BasicText(
                "Cada juego de Switch, en su mejor versión posible en tu Android",
                Modifier.graphicsLayer { alpha = tagline.value; translationY = (1f - tagline.value) * 8.dp.toPx() },
                style = TextStyle(color = c.muted, fontFamily = look.type.body, fontSize = 17.sp, textAlign = TextAlign.Center)
            )
            Spacer(Modifier.height(30.dp))
            Box(
                Modifier
                    .alpha(cta.value)
                    .background(c.accent, RoundedCornerShape(26.dp))
                    .padding(horizontal = 36.dp, vertical = 14.dp)
            ) {
                BasicText("Empezar", style = TextStyle(color = c.accentInk, fontFamily = look.type.body, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp))
            }
            Spacer(Modifier.height(10.dp))
            BasicText("o pulsa A", Modifier.alpha(cta.value), style = TextStyle(color = c.muted, fontFamily = look.type.body, fontSize = 13.sp))
        }
    }
}
