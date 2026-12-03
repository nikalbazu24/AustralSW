// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral.ui.library

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.austral.ui.ambient.AmbientBackground
import dev.austral.ui.common.AustralLogo
import dev.austral.ui.input.KeyGate
import dev.austral.ui.theme.AustralLook
import dev.austral.ui.theme.LibraryView
import dev.austral.ui.theme.LocalAustral
import org.yuzu.yuzu_emu.model.Game

private fun cleanTitle(t: String) = t.replace("[\\t\\n\\r]+".toRegex(), " ").trim()

/** Biblioteca de Austral: Cuadrícula, Lista y Estante, con mando o táctil. */
@Composable
fun LibraryScreen(
    games: List<Game>,
    isReloading: Boolean,
    refreshKey: Int,
    initialFocusKey: String?,
    onFocusKey: (String?) -> Unit,
    playSeconds: (Game) -> Long,
    lastPlayed: (Game) -> Long,
    onPlay: (Game) -> Unit,
    onDetails: (Game) -> Unit,
    onSettings: () -> Unit,
    onAddFolder: () -> Unit
) {
    val look = LocalAustral.current
    val c = look.colors
    val items = remember(games, refreshKey) {
        games.map { LibraryItem(it.path, cleanTitle(it.title), playSeconds(it), lastPlayed(it)) }
    }
    val now = remember(refreshKey) { System.currentTimeMillis() }
    var state by remember { mutableStateOf(LibraryState(items, view = look.ui.libraryView).withFocusKey(initialFocusKey)) }
    LaunchedEffect(items) { state = state.withItems(items) }
    LaunchedEffect(state.view) { look.ui.updateLibraryView(state.view) }
    LaunchedEffect(state.focused?.key) { onFocusKey(state.focused?.key) }
    val gate = remember { KeyGate() }
    val action = primaryAction(hasGames = items.isNotEmpty(), reloading = isReloading)
    val gameFor: (Int) -> Game? = { i -> games.getOrNull(i) }

    val gridState = rememberLazyGridState()
    val listState = rememberLazyListState()
    val shelfState = rememberLazyListState()
    LaunchedEffect(state.focus, state.view) {
        val i = state.focus
        when (state.view) {
            LibraryView.Grid -> if (gridState.layoutInfo.visibleItemsInfo.none { it.index == i && it.offset.y >= 0 }) gridState.animateScrollToItem(i)
            LibraryView.List -> if (listState.layoutInfo.visibleItemsInfo.none { it.index == i }) listState.animateScrollToItem(i)
            LibraryView.Shelf -> shelfState.animateScrollToItem(maxOf(0, i - 3))
        }
    }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    fun gridColumns(): Int = (gridState.layoutInfo.visibleItemsInfo.maxOfOrNull { it.column } ?: 0) + 1

    Box(
        Modifier
            .fillMaxSize()
            .focusRequester(focus)
            .focusable()
            .onPreviewKeyEvent { ev ->
                val code = ev.nativeKeyEvent.keyCode
                val down = ev.type == KeyEventType.KeyDown
                if (down) gate.press(code)
                val up = ev.type == KeyEventType.KeyUp && gate.release(code, ev.nativeKeyEvent.isCanceled)
                when (code) {
                    AndroidKeyEvent.KEYCODE_DPAD_LEFT -> { if (down) state = state.move(-1); true }
                    AndroidKeyEvent.KEYCODE_DPAD_RIGHT -> { if (down) state = state.move(1); true }
                    AndroidKeyEvent.KEYCODE_DPAD_UP -> { if (down) state = state.move(if (state.view == LibraryView.Grid) -gridColumns() else -1); true }
                    AndroidKeyEvent.KEYCODE_DPAD_DOWN -> { if (down) state = state.move(if (state.view == LibraryView.Grid) gridColumns() else 1); true }
                    AndroidKeyEvent.KEYCODE_BUTTON_L1 -> { if (down) state = state.cycleView(-1); true }
                    AndroidKeyEvent.KEYCODE_BUTTON_R1 -> { if (down) state = state.cycleView(1); true }
                    AndroidKeyEvent.KEYCODE_BUTTON_A, AndroidKeyEvent.KEYCODE_ENTER, AndroidKeyEvent.KEYCODE_DPAD_CENTER -> {
                        if (up) {
                            when (action) {
                                PrimaryAction.Play -> gameFor(state.focus)?.let(onPlay)
                                PrimaryAction.AddFolder -> onAddFolder()
                                PrimaryAction.None -> Unit
                            }
                        }
                        true
                    }
                    AndroidKeyEvent.KEYCODE_BUTTON_X -> { if (up) gameFor(state.focus)?.let(onDetails); true }
                    AndroidKeyEvent.KEYCODE_BUTTON_START -> { if (up) onSettings(); true }
                    else -> false
                }
            }
    ) {
        AmbientBackground(theme = look.ui.theme, animate = look.ambient)
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        val compact = isCompact(maxWidth.value)
        Column(
            Modifier
                .fillMaxSize()
                .padding(start = if (compact) 16.dp else 32.dp, end = if (compact) 16.dp else 32.dp, top = 22.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Header(look, state.view, compact, onSettings = onSettings, onView = { state = state.copy(view = it) })
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (items.isEmpty()) {
                    EmptyLibrary(look, isReloading, onAddFolder)
                } else {
                    val sel = state.focused
                    val selGame = gameFor(state.focus)
                    when (state.view) {
                        LibraryView.Grid -> GridView(look, games, state, gridState, sel, selGame, now,
                            onSelect = { state = state.select(it) }, onPlay = onPlay, onDetails = onDetails)
                        LibraryView.List -> ListView(look, games, items, state, listState, now, compact,
                            onSelect = { state = state.select(it) }, onPlay = onPlay)
                        LibraryView.Shelf -> ShelfView(look, games, state, shelfState, sel, selGame, now, compact,
                            onSelect = { state = state.select(it) }, onPlay = onPlay, onDetails = onDetails)
                    }
                }
            }
            Hints(look, if (action == PrimaryAction.AddFolder) "Agregar carpeta" else "Jugar")
        }
        }
    }
}

// ---------- piezas comunes ----------
@Composable
fun Txt(text: String, look: AustralLook, size: TextUnit, color: Color = look.colors.ink, weight: FontWeight = FontWeight.Normal,
        display: Boolean = false, modifier: Modifier = Modifier, maxLines: Int = 1) {
    BasicText(
        text, modifier,
        style = TextStyle(color = color, fontSize = size, fontWeight = weight, fontFamily = if (display) look.type.display else look.type.body),
        maxLines = maxLines, overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun Pill(text: String, look: AustralLook, filled: Boolean, height: Dp = 48.dp, onClick: () -> Unit) {
    val c = look.colors
    val shape = RoundedCornerShape(height / 2)
    Box(
        Modifier
            .height(height)
            .then(if (filled) Modifier.background(c.accent, shape) else Modifier.border(1.dp, c.line, shape))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = if (filled) 30.dp else 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Txt(text, look, 15.sp, color = if (filled) c.accentInk else c.ink, weight = if (filled) FontWeight.ExtraBold else FontWeight.SemiBold)
    }
}

@Composable
private fun Header(look: AustralLook, view: LibraryView, compact: Boolean, onSettings: () -> Unit, onView: (LibraryView) -> Unit) {
    val c = look.colors
    Row(
        Modifier.fillMaxWidth().then(if (compact) Modifier.horizontalScroll(rememberScrollState()) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AustralLogo(c.accent, Modifier.size(28.dp))
            if (!compact) Txt("Austral", look, 22.sp, weight = FontWeight.ExtraBold, display = true)
        }
        Segmented(look, listOf("Biblioteca", "Ajustes"), selected = 0) { if (it == 1) onSettings() }
        if (!compact) Spacer(Modifier.weight(1f))
        Box(
            Modifier
                .height(36.dp)
                .border(1.dp, c.line, RoundedCornerShape(18.dp))
                .clickable(role = Role.Button) { look.ui.cycleTheme() }
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) { Txt("Tema: ${look.ui.theme.label}", look, 13.sp, weight = FontWeight.Bold) }
        Row(
            Modifier.background(c.surface2, RoundedCornerShape(12.dp)).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            LibraryView.values().forEach { v ->
                val on = v == view
                Box(
                    Modifier
                        .size(width = 44.dp, height = 36.dp)
                        .background(if (on) c.accent else Color.Transparent, RoundedCornerShape(9.dp))
                        .clickable(role = Role.Button) { onView(v) }
                        .semantics { contentDescription = v.label },
                    contentAlignment = Alignment.Center
                ) { ViewIcon(v, if (on) c.accentInk else c.muted) }
            }
        }
    }
}

@Composable
fun Segmented(look: AustralLook, labels: List<String>, selected: Int, onPick: (Int) -> Unit) {
    val c = look.colors
    Row(Modifier.background(c.surface2, RoundedCornerShape(12.dp)).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        labels.forEachIndexed { i, l ->
            val on = i == selected
            Box(
                Modifier
                    .height(36.dp)
                    .background(if (on) c.accent else Color.Transparent, RoundedCornerShape(9.dp))
                    .clickable(role = Role.Button) { onPick(i) }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) { Txt(l, look, 14.sp, color = if (on) c.accentInk else c.muted, weight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun ViewIcon(v: LibraryView, color: Color) {
    Canvas(Modifier.size(18.dp)) {
        val u = size.width / 18f
        val r = CornerRadius(2f * u)
        when (v) {
            LibraryView.Grid -> listOf(1f to 1f, 10f to 1f, 1f to 10f, 10f to 10f).forEach {
                drawRoundRect(color, Offset(it.first * u, it.second * u), Size(7f * u, 7f * u), r)
            }
            LibraryView.List -> listOf(2f, 7f, 12f).forEach { y ->
                drawRoundRect(color, Offset(1f * u, y * u), Size(4f * u, 4f * u), CornerRadius(u))
                drawRoundRect(color, Offset(7f * u, (y + 1f) * u), Size(10f * u, 2f * u), CornerRadius(u))
            }
            LibraryView.Shelf -> {
                drawRoundRect(color, Offset(5f * u, 2f * u), Size(8f * u, 14f * u), r)
                drawRoundRect(color.copy(alpha = 0.6f), Offset(0f, 5f * u), Size(4f * u, 8f * u), CornerRadius(u))
                drawRoundRect(color.copy(alpha = 0.6f), Offset(14f * u, 5f * u), Size(4f * u, 8f * u), CornerRadius(u))
            }
        }
    }
}

@Composable
private fun Hints(look: AustralLook, aLabel: String) {
    val c = look.colors
    @Composable
    fun key(k: String, round: Boolean) = Box(
        Modifier
            .then(if (round) Modifier.size(20.dp) else Modifier.height(20.dp))
            .border(1.dp, c.line, if (round) CircleShape else RoundedCornerShape(6.dp))
            .padding(horizontal = if (round) 0.dp else 7.dp),
        contentAlignment = Alignment.Center
    ) { Txt(k, look, 11.sp, weight = FontWeight.Bold) }
    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) { key("L1", false); key("R1", false); Txt("Cambiar vista", look, 13.sp, c.muted) }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) { key("A", true); Txt(aLabel, look, 13.sp, c.muted) }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) { key("X", true); Txt("Ficha", look, 13.sp, c.muted) }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) { key("+", true); Txt("Ajustes", look, 13.sp, c.muted) }
    }
}

@Composable
private fun EmptyLibrary(look: AustralLook, isReloading: Boolean, onAddFolder: () -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.Start) {
        if (isReloading) {
            Txt("Buscando tus juegos…", look, 24.sp, weight = FontWeight.ExtraBold, display = true)
        } else {
            Txt("Tu biblioteca está vacía", look, 28.sp, weight = FontWeight.ExtraBold, display = true)
            Spacer(Modifier.height(10.dp))
            Txt("Elige la carpeta donde guardas tus juegos (NSP, XCI, NSZ o XCZ).", look, 16.sp, look.colors.muted, maxLines = 2)
            Spacer(Modifier.height(20.dp))
            Pill("Agregar carpeta de juegos", look, filled = true, onClick = onAddFolder)
        }
    }
}

@Composable
private fun Meta(look: AustralLook, item: LibraryItem?, now: Long) {
    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
        Txt("Jugado ${formatPlayTime(item?.playSeconds ?: 0)}", look, 14.sp, look.colors.muted)
        Txt("Última vez: ${formatLastPlayed(item?.lastPlayedMillis ?: 0, now)}", look, 14.sp, look.colors.muted)
    }
}

// ---------- vistas ----------
@Composable
private fun GridView(
    look: AustralLook, games: List<Game>, state: LibraryState, gridState: androidx.compose.foundation.lazy.grid.LazyGridState,
    sel: LibraryItem?, selGame: Game?, now: Long, onSelect: (Int) -> Unit, onPlay: (Game) -> Unit, onDetails: (Game) -> Unit
) {
    val c = look.colors
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Txt(sel?.title ?: "", look, 24.sp, weight = FontWeight.ExtraBold, display = true)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(104.dp),
            state = gridState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 10.dp, bottom = 10.dp, start = 4.dp, end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(games, key = { _, g -> g.path }) { i, g ->
                val on = i == state.focus
                val scale by animateFloatAsState(if (on) 1.08f else 1f, animationSpec = tween(if (look.motion) 220 else 0), label = "scale")
                val shape = RoundedCornerShape(10.dp)
                GameCover(
                    g, shape,
                    Modifier
                        .aspectRatio(1f)
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .then(if (on) Modifier.border(3.dp, c.ring, shape) else Modifier)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button) {
                            if (on) onPlay(g) else onSelect(i)
                        },
                    sheen = on
                )
            }
        }
        Meta(look, sel, now)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Pill("Jugar", look, filled = true) { selGame?.let(onPlay) }
            Pill("Ficha del juego", look, filled = false) { selGame?.let(onDetails) }
        }
    }
}

@Composable
private fun ListView(
    look: AustralLook, games: List<Game>, items: List<LibraryItem>, state: LibraryState,
    listState: androidx.compose.foundation.lazy.LazyListState, now: Long, compact: Boolean, onSelect: (Int) -> Unit, onPlay: (Game) -> Unit
) {
    val c = look.colors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.width(40.dp))
            Txt("Juego", look, 13.sp, c.muted, FontWeight.Bold, modifier = Modifier.weight(1f))
            Txt("Jugado", look, 13.sp, c.muted, FontWeight.Bold, modifier = Modifier.width(if (compact) 64.dp else 100.dp))
            if (!compact) Txt("Última vez", look, 13.sp, c.muted, FontWeight.Bold, modifier = Modifier.width(150.dp))
        }
        LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(games, key = { _, g -> g.path }) { i, g ->
                val on = i == state.focus
                val item = items.getOrNull(i)
                val shape = RoundedCornerShape(12.dp)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(if (on) c.surface else Color.Transparent, shape)
                        .then(if (on) Modifier.border(2.dp, c.ring, shape) else Modifier)
                        .clickable(role = Role.Button) { if (on) onPlay(g) else onSelect(i) }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GameCover(g, RoundedCornerShape(6.dp), Modifier.size(40.dp))
                    Txt(item?.title ?: "", look, 15.sp, weight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Txt(formatPlayTime(item?.playSeconds ?: 0), look, 14.sp, c.muted, modifier = Modifier.width(if (compact) 64.dp else 100.dp))
                    if (!compact) Txt(formatLastPlayed(item?.lastPlayedMillis ?: 0, now), look, 14.sp, c.muted, modifier = Modifier.width(150.dp))
                }
            }
        }
    }
}

@Composable
private fun ShelfView(
    look: AustralLook, games: List<Game>, state: LibraryState, shelfState: androidx.compose.foundation.lazy.LazyListState,
    sel: LibraryItem?, selGame: Game?, now: Long, compact: Boolean, onSelect: (Int) -> Unit, onPlay: (Game) -> Unit, onDetails: (Game) -> Unit
) {
    val c = look.colors
    val info: @Composable () -> Unit = {
        Column(Modifier.widthIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Txt(sel?.title ?: "", look, if (compact) 26.sp else 34.sp, weight = FontWeight.ExtraBold, display = true, maxLines = 2)
            Meta(look, sel, now)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Pill("Jugar", look, filled = true) { selGame?.let(onPlay) }
                Pill("Ficha del juego", look, filled = false) { selGame?.let(onDetails) }
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (compact) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (selGame != null) {
                    val shape = RoundedCornerShape(14.dp)
                    GameCover(selGame, shape, Modifier.size(160.dp).border(3.dp, c.ring, shape), sheen = true)
                }
                info()
            }
        } else {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                if (selGame != null) {
                    val shape = RoundedCornerShape(14.dp)
                    GameCover(selGame, shape, Modifier.fillMaxHeight(0.95f).aspectRatio(1f).border(3.dp, c.ring, shape), sheen = true)
                }
                info()
            }
        }
        LazyRow(state = shelfState, horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(4.dp)) {
            itemsIndexed(games, key = { _, g -> g.path }) { i, g ->
                val on = i == state.focus
                val shape = RoundedCornerShape(8.dp)
                GameCover(
                    g, shape,
                    Modifier
                        .size(80.dp)
                        .alpha(if (on) 1f else 0.62f)
                        .then(if (on) Modifier.border(3.dp, c.ring, shape) else Modifier)
                        .clickable(role = Role.Button) { if (on) onPlay(g) else onSelect(i) }
                )
            }
        }
    }
}
