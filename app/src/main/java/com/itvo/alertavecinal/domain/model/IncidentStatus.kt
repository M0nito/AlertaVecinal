package com.itvo.alertavecinal.domain.model

/** Ciclo de vida de una incidencia. */
enum class IncidentStatus {
    PENDIENTE,
    EN_REVISION,
    RESUELTO;

    /**
     * Regla de negocio: el estado solo avanza un paso a la vez
     * (Pendiente → En revisión → Resuelto). No se permite retroceder ni saltar.
     */
    fun canTransitionTo(next: IncidentStatus): Boolean =
        next.ordinal == this.ordinal + 1
}