package com.example.android6sem

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random

class CurrencyViewModel : ViewModel() {
    private val _rate = MutableStateFlow(generateRate())
    val rate: StateFlow<Double> = _rate.asStateFlow()

    private val _previousRate = MutableStateFlow(_rate.value)
    val previousRate: StateFlow<Double> = _previousRate.asStateFlow()

    private val _direction = MutableStateFlow(Direction.NONE)
    val direction: StateFlow<Direction> = _direction.asStateFlow()

    private val _lastUpdateTime = MutableStateFlow(getCurrentTime())
    val lastUpdateTime: StateFlow<String> = _lastUpdateTime.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                delay(5000)
                updateRate()
            }
        }
    }

    fun updateNow() {
        updateRate()
    }

    private fun updateRate() {
        val newRate = generateRate()
        _direction.value = when {
            newRate > _rate.value -> Direction.UP
            newRate < _rate.value -> Direction.DOWN
            else -> Direction.NONE
        }
        _previousRate.value = _rate.value
        _rate.value = newRate
        _lastUpdateTime.value = getCurrentTime()
    }

    private fun generateRate(): Double {
        val base = 90.5
        val delta = Random.nextDouble(-2.0, 2.0)
        return String.format(Locale.US, "%.2f", base + delta).toDouble()
    }


    private fun getCurrentTime(): String {
        val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
        return LocalTime.now().format(formatter)
    }
}

enum class Direction {
    UP, DOWN, NONE
}