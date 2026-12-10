package com.itvo.alertavecinal.presentation.util

import androidx.compose.ui.graphics.Color
import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.model.IncidentStatus

/** Colores de los marcadores por categoría. */
val IncidentCategory.color: Color
    get() = when (this) {
        IncidentCategory.BACHE -> Color(0xFF8D6E63)
        IncidentCategory.ALUMBRADO -> Color(0xFFFFB300)
        IncidentCategory.BASURA -> Color(0xFF43A047)
        IncidentCategory.FUGA_DE_AGUA -> Color(0xFF1E88E5)
        IncidentCategory.SEGURIDAD -> Color(0xFFE53935)
        IncidentCategory.OTRO -> Color(0xFF757575)
    }

/** Colores de la etiqueta de estado. */
val IncidentStatus.color: Color
    get() = when (this) {
        IncidentStatus.PENDIENTE -> Color(0xFFE65100)
        IncidentStatus.EN_REVISION -> Color(0xFF1565C0)
        IncidentStatus.RESUELTO -> Color(0xFF2E7D32)
    }

/** Color del marcador de la ubicación del usuario. */
val UserLocationColor = Color(0xFF6A1B9A)