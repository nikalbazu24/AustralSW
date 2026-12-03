// SPDX-License-Identifier: GPL-3.0-or-later

package dev.austral

import android.app.Application
import android.util.Log
import io.sentry.android.core.SentryAndroid
import org.yuzu.yuzu_emu.BuildConfig

/**
 * Reporte de errores automático de Austral (Sentry).
 *
 * Solo se activa si la compilación trae un DSN (secreto SENTRY_DSN en GitHub).
 * Sin DSN no hace nada, así la app nunca falla por falta de configuración.
 * No envía datos personales: equipo, versión de Android, versión de Austral y el registro del cierre.
 */
object CrashReporting {
    private const val TAG = "AustralCrash"

    fun init(app: Application) {
        val dsn = BuildConfig.SENTRY_DSN
        if (dsn.isBlank()) {
            Log.i(TAG, "Reporte de errores desactivado (sin DSN)")
            return
        }
        try {
            SentryAndroid.init(app) { options ->
                options.dsn = dsn
                options.isSendDefaultPii = false
                options.release = "austral@${BuildConfig.VERSION_NAME}"
                options.isEnableNdk = true
                options.isAttachScreenshot = false
                options.isAttachViewHierarchy = false
            }
        } catch (e: Throwable) {
            Log.w(TAG, "No se pudo iniciar el reporte de errores", e)
        }
    }
}
