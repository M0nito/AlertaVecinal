package com.itvo.alertavecinal.domain.model

/** Estado de sincronización de un reporte entre el dispositivo y la nube. */
enum class SyncStatus {
    /** Ya está guardado en la nube. */
    SYNCED,

    /** Creado sin conexión; espera en la cola local para subirse. */
    PENDING,

    /** Se intentó subir y falló; se reintentará. */
    FAILED
}