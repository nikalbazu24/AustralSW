# Austral · Fase 0 (Cimientos) — Plan de implementación

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Un repositorio `nikalbazu24/Austral` con el código de Eden, que GitHub Actions compila en un APK firmado llamado "Austral", publica solo en Releases y que reporta cierres inesperados.

**Architecture:** El repo es un fork del árbol de Eden (rama `main`) más archivos propios en `austral/` y `.github/`. Un workflow importa y sincroniza Eden (el servidor de Eden no es accesible desde la sesión de Claude, sí desde Actions). Otro workflow compila arm64 con caché y publica en Releases. El cambio de marca solo toca `applicationId`, nombre visible e ícono; los paquetes Java/JNI internos no se renombran.

**Tech Stack:** C++/CMake (motor Eden), Kotlin/Gradle (app Android), Android NDK, GitHub Actions, Sentry Android SDK (reporte de errores).

**Spec:** Documento "Austral — Proyecto de emulador de Switch para Android" (https://claude.ai/artifact/KvVJyuB9tFNfMBjHGWDnik), secciones Cómo está construido, Hoja de ruta (Fase 0), Reglas legales.

## Global Constraints

- Licencia GPL-3.0; crédito visible a Yuzu, Eden y Lemon en README y en la pantalla "Acerca de".
- Nada de Nintendo en el repo ni en el APK: sin llaves, firmware, juegos, logos ni personajes.
- `applicationId` = `dev.austral.emu` (se instala junto a Eden sin pisarlo). Nombre visible = `Austral`.
- Solo arm64-v8a. Android 11 o superior (lo que ya exige Eden).
- Cada push a `main` publica una versión en Releases sin que nadie lo pida (preferencia de Nicolás).
- El reporte de errores no envía datos personales: solo equipo, versión de Android, versión de Austral y el registro del cierre.
- Equipo de referencia para probar: AYN Odin 2 Portal (Snapdragon 8 Gen 2, 8 GB).

## Review Focus

- **Sin secretos de firma** (fork o PR de otra persona): el build debe terminar con un APK firmado con la llave de depuración y marcado "sin firmar", no fallar.
- **Sin `SENTRY_DSN`**: la app arranca normal y el reporte queda desactivado; nunca un cierre por falta de configuración.
- **Actualizar sobre una versión anterior**: dos APK seguidos con la misma llave se instalan uno encima del otro sin borrar datos.
- **Eden cambia su forma de compilar** tras una sincronización: el workflow de build falla con un mensaje claro y la versión publicada anterior sigue disponible.
- **Build que pasa el tiempo límite de Actions** (6 h): la caché de compilación debe guardarse aunque el job se corte.

---

### Task 1: Repositorio base con el código de Eden

**Files:**
- Create: `.github/workflows/sync-eden.yml`
- Create: `README.md`, `austral/CREDITS.md`
- Keep: `LICENSE*` de Eden tal cual

**Interfaces:**
- Produces: rama `main` con el árbol de Eden en la raíz; rama `eden-upstream` espejo exacto de Eden `master`; variable de repo `EDEN_COMMIT` documentada en el README.

- [ ] **Step 1:** Nicolás crea el repo vacío público `nikalbazu24/Austral` en https://github.com/new (sin README). Claude lo conecta con `add_repo` (acceso push).
- [ ] **Step 2:** Escribir `sync-eden.yml`: disparadores `workflow_dispatch` y `schedule` semanal (lunes); clona `https://git.eden-emu.dev/eden-emu/eden.git` con submódulos, empuja a `eden-upstream`; si `main` existe, abre un PR `eden-upstream → main` con `gh pr create`; si no existe, crea `main` desde `eden-upstream`. Permisos: `contents: write`, `pull-requests: write`.
- [ ] **Step 3:** Escribir `README.md` (qué es Austral, reglas legales del spec, cómo descargar) y `austral/CREDITS.md` (Yuzu, Eden, Lemon con enlaces y licencias).
- [ ] **Step 4:** Commit y push de esos 3 archivos a una rama `setup`; Nicolás o Claude ejecuta el workflow una vez.
- [ ] **Step 5: Verificar:** `git ls-remote origin main eden-upstream` muestra ambas ramas; `git log -1 main` es un commit de Eden; luego fusionar `setup` en `main`.

### Task 2: Compilación en la nube

**Files:**
- Create: `.github/workflows/android-build.yml`
- Create: `austral/ci/build-android.sh`

**Interfaces:**
- Consumes: rama `main` (Task 1).
- Produces: artefacto `austral-arm64.apk` subido por el job `build`; script `austral/ci/build-android.sh <build-type>` que deja el APK en `out/austral-arm64.apk`.

- [ ] **Step 1:** Leer los scripts de compilación Android que trae Eden (`.ci/` y `src/android/`) y copiar en `build-android.sh` exactamente sus pasos (CMake, NDK, tarea Gradle), apuntando la salida a `out/austral-arm64.apk`.
- [ ] **Step 2:** `android-build.yml`: en `push` a `main`, `pull_request` y `workflow_dispatch`; `ubuntu-latest`, JDK 17, NDK de la versión que pide Eden, caché `ccache` + Gradle con `actions/cache` (clave por hash de `CMakeLists.txt` y `build.gradle.kts`), `timeout-minutes: 340`, guardado de caché con `if: always()`.
- [ ] **Step 3: Verificar:** el workflow termina en verde y el artefacto existe; `aapt dump badging` sobre el APK muestra `package: name='org.yuzu.yuzu_emu'` o el id actual de Eden (aún sin cambio de marca).
- [ ] **Step 4:** Commit.

### Task 3: Cambio de marca a Austral

**Files:**
- Modify: `src/android/app/build.gradle.kts` (`applicationId`, `versionName`)
- Modify: `src/android/app/src/main/res/values/strings.xml` (`app_name`) y recursos de ícono `mipmap-*`
- Create: `austral/branding/ic_launcher.svg`

**Interfaces:**
- Produces: `applicationId "dev.austral.emu"`, `versionName` = `0.0.<número de run>-austral`.

- [ ] **Step 1:** Ícono provisional propio (montaña + arco, colores del boceto: `#0A0E13` fondo, `#3DD6C3` trazo) exportado a los tamaños `mipmap` que ya usa el proyecto.
- [ ] **Step 2:** Cambiar `applicationId`, `app_name` y `versionName` (leer `GITHUB_RUN_NUMBER`, `0` si no existe).
- [ ] **Step 3: Verificar:** `aapt dump badging` muestra `package: name='dev.austral.emu'` y `application-label:'Austral'`; el APK se instala en la Odin 2 Portal junto a Eden.
- [ ] **Step 4:** Commit.

### Task 4: Firma y Releases automáticos

**Files:**
- Modify: `.github/workflows/android-build.yml` (job `release`)
- Modify: `src/android/app/build.gradle.kts` (`signingConfigs.release` desde variables de entorno)

**Interfaces:**
- Consumes: secretos `AUSTRAL_KEYSTORE_B64`, `AUSTRAL_KEYSTORE_PASS`, `AUSTRAL_KEY_ALIAS`, `AUSTRAL_KEY_PASS`.
- Produces: Release `austral-v0.0.<run>` (prerelease) con `Austral-v0.0.<run>-arm64.apk` y notas generadas de los commits.

- [ ] **Step 1:** Claude genera la llave (`keytool`, RSA 4096, validez 10000 días) y entrega a Nicolás el archivo y los valores; Nicolás los pega él mismo en Settings › Secrets del repo.
- [ ] **Step 2:** `signingConfigs.release` lee las 4 variables; si falta alguna, usa la firma de depuración y agrega `-sin-firmar` al nombre del APK (caso Review Focus 1).
- [ ] **Step 3:** Job `release` (solo `push` a `main`, `needs: build`): `softprops/action-gh-release` con tag `austral-v0.0.${{ github.run_number }}`, `prerelease: true`, `generate_release_notes: true`.
- [ ] **Step 4: Verificar:** tras un push aparece la Release con el APK; instalar dos versiones seguidas en la Odin 2 Portal actualiza sin borrar datos (Review Focus 3).
- [ ] **Step 5:** Commit.

### Task 5: Reporte de errores automático

**Files:**
- Modify: `src/android/app/build.gradle.kts` (dependencia `io.sentry:sentry-android`, `buildConfigField SENTRY_DSN`)
- Create: `src/android/app/src/main/java/dev/austral/CrashReporting.kt`
- Modify: la clase `Application` de Eden (llamar a `CrashReporting.init(this)` en `onCreate`)

**Interfaces:**
- Produces: `object CrashReporting { fun init(app: Application) }`; no hace nada si `BuildConfig.SENTRY_DSN` está vacío.

- [ ] **Step 1:** Nicolás crea una cuenta gratis en sentry.io, un proyecto Android, y pega su DSN como secreto `SENTRY_DSN`.
- [ ] **Step 2:** `CrashReporting.init`: `SentryAndroid.init` con `sendDefaultPii = false`, `release = versionName`, captura de cierres nativos (NDK) activada; sale sin hacer nada con DSN vacío (Review Focus 2).
- [ ] **Step 3: Verificar:** build sin `SENTRY_DSN` arranca normal; build con DSN y un cierre forzado en una versión de prueba hace llegar el aviso al correo de Nicolás desde Sentry.
- [ ] **Step 4:** Commit; esta versión cierra la Fase 0.

### Puerta de la Fase 0

Nicolás instala la última Release en la Odin 2 Portal, carga sus llaves y firmware y abre un juego suyo. Si abre, pasamos a la Fase 1.
