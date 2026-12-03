# Austral · Fase 1.1 (Temas, intro y biblioteca nueva) — Plan de implementación

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** La app abre con la intro animada de Austral y muestra la biblioteca nueva (Cuadrícula, Lista, Estante) en cualquiera de los tres temas, con su fondo animado, reemplazando la lista de juegos de Eden.

**Architecture:** La interfaz nueva se escribe en Jetpack Compose dentro de `dev.austral.ui` y se monta con `ComposeView` en los fragmentos existentes de Eden, así se reutilizan sus ViewModels, la navegación y el arranque de juegos. La emulación (`EmulationFragment`) no se toca. Los temas son datos (tokens) y una preferencia guardada; la lógica pura (tokens, preferencias, ordenamiento) tiene pruebas JVM.

**Tech Stack:** Kotlin 1.9.20, Jetpack Compose (compilador 1.5.4, BOM 2024.10.01), Coil 2.2.2 (ya está), JUnit 4.

**Spec:** Boceto aprobado "Austral — Boceto de la app" (https://claude.ai/artifact/EQB248wK4GDZ8Q1b1cYUqc), página Prototipo completo (`project/App.dc.html`), y el documento del proyecto (https://claude.ai/artifact/KvVJyuB9tFNfMBjHGWDnik), metas 5 y 6.

## Global Constraints

- Tokens de color exactos del boceto (`austral-gen/app.py`, dict `THEMES`): Glaciar, Aurora, Cordillera. Tema por defecto: Aurora.
- Tipografías: Glaciar = Bricolage Grotesque; Aurora = Syne (títulos) + Manrope (texto); Cordillera = Archivo (títulos con ancho 125 %). Licencia OFL; se agregan como fuentes descargables de Google Fonts (`res/font/*.xml`), sin incrustar binarios.
- Animaciones: solo `graphicsLayer` (translación, escala, alfa) y trazos; nada de blur en esta fase. Niveles: Completas, Reducidas (sin fondo animado), Apagadas (sin movimiento). Si Android tiene la escala de animación en 0, se usa Apagadas.
- Objetivo de rendimiento de la interfaz: 60 fps en la Odin 2 Portal; el fondo animado se pausa al abrir un juego.
- Textos en español, en el tono del boceto. Sin nombres ni imágenes de Nintendo.
- Todo cambio de código de Eden se marca con `// Austral:` y se mantiene mínimo.
- Cada push a main publica una Release (ya configurado).

## Review Focus

- **Biblioteca vacía** (sin carpeta de juegos): debe mostrar un mensaje que invite a agregar la carpeta, no una pantalla en blanco.
- **Juego sin ícono** o con título muy largo: portada de reemplazo con el color del tema y título cortado con "…", sin desbordar.
- **Mando**: L1/R1 cambian de vista, flechas mueven la selección, A abre el juego; sin mando, todo funciona con el táctil.
- **Rotación o cambio de tamaño de ventana** (multiventana): la biblioteca se reacomoda sin perder la selección.
- **Animaciones apagadas en Android**: ninguna animación corre, la intro se salta.

---

### Task 1: Compose en el proyecto y pruebas JVM

**Files:**
- Modify: `src/android/app/build.gradle.kts` (`buildFeatures.compose = true`, `composeOptions.kotlinCompilerExtensionVersion = "1.5.4"`, BOM y dependencias `ui`, `foundation`, `animation`, `ui-tooling-preview`; `testImplementation("junit:junit:4.13.2")`)
- Modify: `.github/workflows/austral-android.yml` (paso "Pruebas" que corre `./gradlew :app:testMainlineReleaseUnitTest` desde `src/android` antes de Compilar)
- Create: `src/android/app/src/test/java/dev/austral/SmokeTest.kt`

- [ ] **Step 1:** Prueba `SmokeTest.compilesAndRuns()` que afirma `assertEquals(2, 1 + 1)`.
- [ ] **Step 2:** Agregar Compose y JUnit; paso de pruebas en CI.
- [ ] **Step 3: Verificar:** el workflow muestra el paso Pruebas en verde y el APK se compila.
- [ ] **Step 4:** Commit.

### Task 2: Sistema de temas

**Files:**
- Create: `src/android/app/src/main/java/dev/austral/ui/theme/AustralTheme.kt`, `ThemePrefs.kt`, `AustralFonts.kt`
- Create: `src/android/app/src/main/res/font/` (fuentes descargables) y `res/values/font_certs.xml`
- Test: `src/android/app/src/test/java/dev/austral/ui/theme/AustralThemeTest.kt`, `ThemePrefsTest.kt`

**Interfaces:**
- Produces: `enum class AustralThemeId { Glaciar, Aurora, Cordillera }`; `data class AustralColors(bg, surface, surface2, ink, muted, accent, accentInk, line, ring, veil: Color, covers: List<Color>)`; `fun colorsFor(id: AustralThemeId): AustralColors`; `enum class AnimLevel { Full, Reduced, Off }`; `enum class LibraryView { Grid, List, Shelf }`; `class ThemePrefs(store: KeyValueStore)` con `theme`, `animLevel`, `libraryView` (lectura/escritura, defaults Aurora, Full, Grid); `interface KeyValueStore { fun getString(k: String): String?; fun putString(k: String, v: String) }` con implementación sobre `SharedPreferences`; `val LocalAustral = staticCompositionLocalOf<AustralUi>()`; `@Composable fun AustralTheme(prefs: ThemePrefs, content: @Composable () -> Unit)`.

- [ ] **Step 1:** Pruebas: `colorsFor(Aurora).bg == Color(0xFF121A3E)`, `colorsFor(Glaciar).accent == Color(0xFF0B6F95)`, `colorsFor(Cordillera).accent == Color(0xFFF2A541)`; `ThemePrefs` con un store vacío devuelve Aurora/Full/Grid; valor guardado inválido vuelve al default.
- [ ] **Step 2:** Ver fallar; implementar; ver pasar.
- [ ] **Step 3:** Commit.

### Task 3: Fondos animados

**Files:**
- Create: `src/android/app/src/main/java/dev/austral/ui/ambient/AmbientBackground.kt` (`AuroraAmbient`, `GlaciarAmbient`, `CordilleraAmbient`)
- Test: `src/android/app/src/test/java/dev/austral/ui/ambient/AmbientSpecTest.kt`

**Interfaces:**
- Produces: `@Composable fun AmbientBackground(theme: AustralThemeId, level: AnimLevel, modifier: Modifier)`; `fun ambientEnabled(level: AnimLevel, systemAnimScale: Float): Boolean` (false si Reduced/Off o escala 0).
- Formas y duraciones copiadas del boceto: aurora 26 s y 38 s; estrellas 28 que titilan; hielo 5 placas a 40 s, 16 copos a 9–18 s, destello 18 s; cordillera curvas que se dibujan en 2,4 s y se mecen a 60 s, neblina 48 s y 70 s.

- [ ] **Step 1:** Pruebas de `ambientEnabled` (Full+1.0 → true; Reduced → false; Off → false; Full+0.0 → false).
- [ ] **Step 2:** Implementar; fondo estático cuando `ambientEnabled` es false.
- [ ] **Step 3:** Commit.

### Task 4: Intro

**Files:**
- Create: `src/android/app/src/main/java/dev/austral/ui/intro/IntroOverlay.kt`
- Modify: `src/android/app/src/main/java/org/yuzu/yuzu_emu/ui/main/MainActivity.kt` (montar la intro sobre el contenido al abrir la app)

**Interfaces:**
- Produces: `@Composable fun IntroOverlay(onDone: () -> Unit)`: logo que se dibuja (1,3 s), "Austral" (desde 1,1 s), lema (1,5 s), "Empezar" (2 s); se cierra con toque, botón A o a los 4 s. Con animaciones apagadas llama `onDone` al instante.

- [ ] **Step 1:** Implementar y montar; la intro aparece una vez por arranque en frío, no al volver de un juego.
- [ ] **Step 2: Verificar** en la Release: la intro aparece y se salta con A.
- [ ] **Step 3:** Commit.

### Task 5: Biblioteca nueva

**Files:**
- Create: `src/android/app/src/main/java/dev/austral/ui/library/LibraryScreen.kt`, `LibraryState.kt`, `GameCover.kt`
- Modify: `src/android/app/src/main/java/org/yuzu/yuzu_emu/ui/GamesFragment.kt` (su vista pasa a ser un `ComposeView` con `LibraryScreen`; el código de Eden queda comentado con `// Austral:` donde se reemplaza)
- Test: `src/android/app/src/test/java/dev/austral/ui/library/LibraryStateTest.kt`

**Interfaces:**
- Consumes: `GamesViewModel.games: StateFlow<List<Game>>`, `GameIconUtils.getGameIcon(...)`, `NativeLibrary.playTimeManagerGetPlayTime(programId)`, la acción de navegación que usa `GameAdapter` para lanzar un juego.
- Produces: `data class LibraryState(games: List<LibraryItem>, focus: Int, view: LibraryView)`; `fun LibraryState.move(delta: Int): LibraryState` (circular); `fun LibraryState.cycleView(dir: Int): LibraryState` (L1 = -1, R1 = +1, circular); `fun formatPlayTime(seconds: Long): String` ("0 h", "42 h", "45 min" si < 1 h); `@Composable fun LibraryScreen(state, onPlay, onDetails, onSettings, onAddFolder)`.

- [ ] **Step 1:** Pruebas: `move(1)` en el último vuelve a 0; `move(-1)` en 0 va al último; lista vacía no cae; `cycleView(1)` Grid→List→Shelf→Grid; `formatPlayTime(0) == "0 h"`, `formatPlayTime(2700) == "45 min"`, `formatPlayTime(151200) == "42 h"`.
- [ ] **Step 2:** Ver fallar; implementar estado y pantalla (encabezado con pestañas Biblioteca/Ajustes, selector de vista, tres vistas, barra de botones del mando, estado vacío con "Agregar carpeta de juegos").
- [ ] **Step 3:** "Ajustes" abre los ajustes actuales de Eden; "Ficha del juego" abre las propiedades actuales de Eden (se reemplazan en la Fase 1.2).
- [ ] **Step 4: Verificar** en la Release, en la Odin 2 Portal: las tres vistas, los tres temas (cambiables temporalmente desde una opción "Tema" agregada al final de los ajustes de Eden), lanzar un juego.
- [ ] **Step 5:** Commit.

## Lo que sigue (planes aparte)

1.2 Ficha del juego y ventana de ajustes por juego (con desenfoque) · 1.3 Menú de Ajustes nuevo · 1.4 Asistente de bienvenida e importación · 1.5 Menú rápido en partida · 1.6 Segunda pantalla de la Thor.
