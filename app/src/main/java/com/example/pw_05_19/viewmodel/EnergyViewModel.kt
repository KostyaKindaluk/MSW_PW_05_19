package com.example.pw_05_19.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw_05_19.data.EnergyPoint
import com.example.pw_05_19.data.EnergySummary
import com.example.pw_05_19.data.Period
import com.example.pw_05_19.data.getConsumerPoints
import com.example.pw_05_19.data.getSummary
import com.example.pw_05_19.data.getTimePoints
import com.example.pw_05_19.repository.EnergyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class EnergyViewModel : ViewModel() {
    private val repository = EnergyRepository()

    private val records = repository.getRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _period = MutableStateFlow(Period.DAY)
    val period: StateFlow<Period> = _period.asStateFlow()

    private val _zoom = MutableStateFlow(1f)
    val zoom: StateFlow<Float> = _zoom.asStateFlow()

    val timePoints: StateFlow<List<EnergyPoint>> = combine(records, _period) { records, period ->
        getTimePoints(records, period)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consumerPoints: StateFlow<List<EnergyPoint>> = combine(records, _period) { records, period ->
        getConsumerPoints(records, period)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val summary: StateFlow<EnergySummary?> = timePoints
        .map { getSummary(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun onPeriodChange(period: Period) {
        _period.value = period
    }

    fun onZoomChange(zoom: Float) {
        _zoom.value = zoom
    }
}
