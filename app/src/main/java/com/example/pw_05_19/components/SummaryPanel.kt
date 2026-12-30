package com.example.pw_05_19.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pw_05_19.data.EnergySummary

@Composable
fun SummaryPanel(summary: EnergySummary) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Показники за період", fontWeight = FontWeight.Bold)
            InfoRow("Загальне споживання:", String.format("%.1f кВт·год", summary.total))
            InfoRow("Середнє споживання:", String.format("%.1f кВт·год", summary.average))
            InfoRow("Пікове споживання:", String.format("%.1f кВт·год", summary.peak.value))
            InfoRow("Час піку:", summary.peak.label)
        }
    }
}
