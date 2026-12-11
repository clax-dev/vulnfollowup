package com.intermodular.vulnfollowup.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.intermodular.vulnfollowup.android.ui.theme.SeverityColors

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text("Reintentar") }
    }
}

// Etiqueta de color con la severidad; "SIN VALORAR" si no tiene CVSS
@Composable
fun SeverityBadge(severity: String?, modifier: Modifier = Modifier) {
    val (label, color) = when (severity) {
        "CRITICAL" -> "CRÍTICA" to SeverityColors.Critical
        "HIGH" -> "ALTA" to SeverityColors.High
        "MEDIUM" -> "MEDIA" to SeverityColors.Medium
        "LOW" -> "BAJA" to SeverityColors.Low
        "NONE" -> "NINGUNA" to SeverityColors.None
        else -> "SIN VALORAR" to SeverityColors.None
    }
    Text(
        text = label,
        color = Color.White,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .background(color, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

fun statusLabel(status: String): String = when (status) {
    "OPEN" -> "Abierta"
    "PENDING_REMEDIATION" -> "Pendiente de remediar"
    "RESOLVED" -> "Resuelta"
    "CLOSED" -> "Cerrada"
    else -> status
}
