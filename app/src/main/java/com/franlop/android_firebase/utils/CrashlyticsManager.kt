package com.franlop.android_firebase.utils

import com.google.firebase.crashlytics.FirebaseCrashlytics

class CrashlyticsManager {

    private val crashlytics = FirebaseCrashlytics.getInstance()

    // Fuerza un cierre inesperado para probar que los reportes llegan
    fun forceCrash(): Nothing {
        throw RuntimeException("Crash de prueba desde la app")
    }

    // Registra un error sin cerrar la app (aparece como "non-fatal")
    fun logNonFatal(message: String, throwable: Throwable? = null) {
        crashlytics.log(message)
        crashlytics.recordException(throwable ?: Exception(message))
    }

    // Asocia los reportes con un usuario
    fun setUser(userId: String) {
        crashlytics.setUserId(userId)
    }
}