package com.example.pw_05_19.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

const val HOUR = 3600000L

enum class Period(val title: String, val days: Int) {
    DAY("День", 1),
    WEEK("Тиждень", 7),
    MONTH("Місяць", 30)
}

data class EnergySummary(
    val total: Double,
    val average: Double,
    val peak: EnergyPoint
)

fun filterByPeriod(records: List<EnergyRecord>, period: Period): List<EnergyRecord> {
    val lastTime = records.maxOfOrNull { it.time } ?: return emptyList()
    if (period == Period.DAY) {
        return records.filter { it.time > lastTime - 24 * HOUR }
    }

    val calendar = Calendar.getInstance()
    calendar.timeInMillis = lastTime
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    calendar.add(Calendar.DAY_OF_MONTH, 1 - period.days)
    return records.filter { it.time >= calendar.timeInMillis }
}

fun getTimePoints(records: List<EnergyRecord>, period: Period): List<EnergyPoint> {
    val pattern = if (period == Period.DAY) "HH:00" else "dd.MM"
    val dateFormat = SimpleDateFormat(pattern, Locale.getDefault())
    return filterByPeriod(records, period)
        .groupBy { dateFormat.format(Date(it.time)) }
        .map { (label, group) -> EnergyPoint(label, group.sumOf { it.energy }) }
}

fun getConsumerPoints(records: List<EnergyRecord>, period: Period): List<EnergyPoint> {
    val periodRecords = filterByPeriod(records, period)
    return Consumer.entries.map { consumer ->
        EnergyPoint(
            consumer.title,
            periodRecords.filter { it.consumer == consumer }.sumOf { it.energy }
        )
    }
}

fun getSummary(points: List<EnergyPoint>): EnergySummary? {
    val peak = points.maxByOrNull { it.value } ?: return null
    return EnergySummary(
        total = points.sumOf { it.value },
        average = points.map { it.value }.average(),
        peak = peak
    )
}
