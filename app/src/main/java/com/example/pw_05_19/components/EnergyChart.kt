package com.example.pw_05_19.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pw_05_19.data.EnergyPoint

@Composable
fun EnergyChart(
    points: List<EnergyPoint>,
    unit: String,
    zoom: Float = 1f,
    showLine: Boolean = true
) {
    if (points.isEmpty()) {
        Text("Даних немає")
        return
    }

    var selectedLabel by remember { mutableStateOf<String?>(null) }
    val maxValue = points.maxOf { it.value }.coerceAtLeast(1.0)
    val textMeasurer = rememberTextMeasurer()
    val textStyle = TextStyle(fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface)

    Row(modifier = Modifier.fillMaxWidth()) {
        AxisLabels(maxValue, textMeasurer, textStyle)

        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            val chartWidth = maxWidth * zoom

            Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                ChartCanvas(
                    points = points,
                    unit = unit,
                    maxValue = maxValue,
                    showLine = showLine,
                    selectedLabel = selectedLabel,
                    onSelect = { selectedLabel = if (selectedLabel == it) null else it },
                    textMeasurer = textMeasurer,
                    textStyle = textStyle,
                    modifier = Modifier
                        .width(chartWidth)
                        .height(220.dp)
                )
            }
        }
    }
}

@Composable
private fun AxisLabels(maxValue: Double, textMeasurer: TextMeasurer, textStyle: TextStyle) {
    Canvas(
        modifier = Modifier
            .width(36.dp)
            .height(220.dp)
    ) {
        for (part in 0..4) {
            val text = textMeasurer.measure(String.format("%.0f", maxValue * part / 4), textStyle)
            val y = getChartY(maxValue * part / 4, maxValue)
            drawText(text, topLeft = Offset(0f, y - text.size.height / 2))
        }
    }
}

@Composable
private fun ChartCanvas(
    points: List<EnergyPoint>,
    unit: String,
    maxValue: Double,
    showLine: Boolean,
    selectedLabel: String?,
    onSelect: (String) -> Unit,
    textMeasurer: TextMeasurer,
    textStyle: TextStyle,
    modifier: Modifier
) {
    val barColor = MaterialTheme.colorScheme.primaryContainer
    val selectedColor = MaterialTheme.colorScheme.primary
    val lineColor = MaterialTheme.colorScheme.tertiary
    val averageColor = MaterialTheme.colorScheme.error
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val tooltipColor = MaterialTheme.colorScheme.surfaceVariant

    Canvas(
        modifier = modifier.pointerInput(points) {
            detectTapGestures { offset ->
                val index = (offset.x / size.width * points.size).toInt()
                onSelect(points[index.coerceIn(points.indices)].label)
            }
        }
    ) {
        val stepX = size.width / points.size
        val bottom = getChartY(0.0, maxValue)

        for (part in 0..4) {
            val y = getChartY(maxValue * part / 4, maxValue)
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y))
        }

        points.forEachIndexed { index, point ->
            val y = getChartY(point.value, maxValue)
            drawRect(
                color = if (point.label == selectedLabel) selectedColor else barColor,
                topLeft = Offset(stepX * index + stepX * 0.15f, y),
                size = Size(stepX * 0.7f, bottom - y)
            )
        }

        if (showLine) {
            drawValueLine(points, maxValue, lineColor)

            val averageY = getChartY(points.map { it.value }.average(), maxValue)
            drawLine(
                color = averageColor,
                start = Offset(0f, averageY),
                end = Offset(size.width, averageY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
            )
        }

        drawPointLabels(points, textMeasurer, textStyle)

        val selectedIndex = points.indexOfFirst { it.label == selectedLabel }
        if (selectedIndex != -1) {
            val point = points[selectedIndex]
            val text = textMeasurer.measure(
                String.format("%s: %.1f %s", point.label, point.value, unit), textStyle
            )
            val maxX = (size.width - text.size.width).coerceAtLeast(0f)
            val x = (stepX * (selectedIndex + 0.5f) - text.size.width / 2).coerceIn(0f, maxX)
            drawRect(
                color = tooltipColor,
                topLeft = Offset(x, 0f),
                size = Size(text.size.width.toFloat(), text.size.height.toFloat())
            )
            drawText(text, topLeft = Offset(x, 0f))
        }
    }
}

private fun DrawScope.getChartY(value: Double, maxValue: Double): Float {
    val top = 24.dp.toPx()
    val bottom = size.height - 24.dp.toPx()
    return bottom - (bottom - top) * (value / maxValue).toFloat()
}

private fun DrawScope.drawValueLine(points: List<EnergyPoint>, maxValue: Double, color: Color) {
    val stepX = size.width / points.size
    for (i in points.indices) {
        val end = Offset(stepX * (i + 0.5f), getChartY(points[i].value, maxValue))
        if (i > 0) {
            val start = Offset(stepX * (i - 0.5f), getChartY(points[i - 1].value, maxValue))
            drawLine(color, start, end, strokeWidth = 2.dp.toPx())
        }
        drawCircle(color, radius = 3.dp.toPx(), center = end)
    }
}

private fun DrawScope.drawPointLabels(
    points: List<EnergyPoint>,
    textMeasurer: TextMeasurer,
    textStyle: TextStyle
) {
    val stepX = size.width / points.size
    var lastRight = 0f
    points.forEachIndexed { index, point ->
        val text = textMeasurer.measure(point.label, textStyle)
        val x = stepX * (index + 0.5f) - text.size.width / 2
        if (index == 0 || x > lastRight + 4.dp.toPx()) {
            drawText(text, topLeft = Offset(x, size.height - text.size.height))
            lastRight = x + text.size.width
        }
    }
}
