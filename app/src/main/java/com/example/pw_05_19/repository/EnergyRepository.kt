package com.example.pw_05_19.repository

import com.example.pw_05_19.data.Consumer
import com.example.pw_05_19.data.EnergyRecord
import com.example.pw_05_19.data.HOUR
import java.util.Calendar
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

const val UPDATE_DELAY = 5000L

class EnergyRepository {
    fun getRecords(): Flow<List<EnergyRecord>> = flow {
        var lastTime = System.currentTimeMillis()
        var records = (30 * 24 downTo 0).flatMap { createRecords(lastTime - it * HOUR) }
        while (true) {
            emit(records)
            delay(UPDATE_DELAY)
            lastTime += HOUR
            records = records.drop(Consumer.entries.size) + createRecords(lastTime)
        }
    }

    private fun createRecords(time: Long): List<EnergyRecord> {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = time
        val isDay = calendar.get(Calendar.HOUR_OF_DAY) in 8..20

        return Consumer.entries.map { consumer ->
            val factor = if (isDay) 1.0 else 0.6
            EnergyRecord(time, consumer, consumer.basePower * factor * Random.nextDouble(0.8, 1.2))
        }
    }
}
