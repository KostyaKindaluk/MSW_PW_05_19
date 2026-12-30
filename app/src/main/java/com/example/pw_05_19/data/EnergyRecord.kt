package com.example.pw_05_19.data

enum class Consumer(val title: String, val basePower: Double) {
    MIXER("Мішалки", 12.0),
    PUMP("Насоси", 8.0),
    HEATING("Підігрів", 20.0),
    LIGHTING("Освітлення", 3.0)
}

data class EnergyRecord(
    val time: Long,
    val consumer: Consumer,
    val energy: Double
)
