package com.itvo.alertavecinal.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.itvo.alertavecinal.domain.model.IncidentStatus
import com.itvo.alertavecinal.presentation.util.color
import com.itvo.alertavecinal.presentation.util.label

/** Etiqueta de color con el estado de la incidencia. */
@Composable
fun StatusBadge(status: IncidentStatus, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(50),
        color = status.color.copy(alpha = 0.15f),
        modifier = modifier
    ) {
        Text(
            text = status.label,
            color = status.color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}