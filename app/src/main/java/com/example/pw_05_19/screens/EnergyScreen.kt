package com.example.pw_05_19.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw_05_19.components.EnergyChart
import com.example.pw_05_19.components.OptionButtons
import com.example.pw_05_19.components.ScreenTitle
import com.example.pw_05_19.components.SectionTitle
import com.example.pw_05_19.components.SummaryPanel
import com.example.pw_05_19.data.Period
import com.example.pw_05_19.viewmodel.EnergyViewModel

@Composable
fun EnergyScreen(modifier: Modifier = Modifier, viewModel: EnergyViewModel = viewModel()) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isLargeScreen = maxWidth > 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            ScreenTitle("Енергоспоживання установки")

            if (isLargeScreen) {
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        TimePanel(viewModel)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        ConsumersPanel(viewModel)
                    }
                }
            } else {
                TimePanel(viewModel)
                ConsumersPanel(viewModel)
            }
        }
    }
}

@Composable
private fun TimePanel(viewModel: EnergyViewModel) {
    val period by viewModel.period.collectAsState()
    val zoom by viewModel.zoom.collectAsState()
    val points by viewModel.timePoints.collectAsState()

    OptionButtons(
        title = "Період:",
        options = Period.entries.map { it.title },
        selectedIndex = period.ordinal,
        onSelect = { viewModel.onPeriodChange(Period.entries[it]) }
    )

    SectionTitle("Споживання за часом, кВт·год")
    EnergyChart(points = points, unit = "кВт·год", zoom = zoom)
    Text(String.format("Масштаб: %.1f", zoom))
    Slider(
        value = zoom,
        onValueChange = { viewModel.onZoomChange(it) },
        valueRange = 1f..5f
    )
}

@Composable
private fun ConsumersPanel(viewModel: EnergyViewModel) {
    val points by viewModel.consumerPoints.collectAsState()
    val summary by viewModel.summary.collectAsState()

    summary?.let { SummaryPanel(it) }
    SectionTitle("Споживання за обладнанням, кВт·год")
    EnergyChart(points = points, unit = "кВт·год", showLine = false)
}
