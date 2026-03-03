package com.example.android6sem

// CurrencyViewModel.kt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*
import kotlin.random.Random

data class CurrencyRate(
    val value: Double,
    val timestamp: Long,
    val trend: Trend = Trend.NEUTRAL,
    val formattedValue: String = ""
) {
    enum class Trend {
        UP, DOWN, NEUTRAL
    }
}

class CurrencyViewModel : ViewModel() {

    // Начальный курс ~ 90.5
    private val _currencyRate = MutableStateFlow(
        CurrencyRate(
            value = 90.5,
            timestamp = System.currentTimeMillis(),
            formattedValue = formatCurrency(90.5)
        )
    )
    val currencyRate: StateFlow<CurrencyRate> = _currencyRate.asStateFlow()

    private var lastRate = 90.5

    init {
        // Запускаем автоматическое обновление каждые 5 секунд
        startAutoUpdate()
    }

    private fun startAutoUpdate() {
        viewModelScope.launch {
            while (true) {
                delay(5000) // 5 секунд
                generateNewRate()
            }
        }
    }

    fun refreshRate() {
        viewModelScope.launch {
            generateNewRate()
        }
    }

    private fun generateNewRate() {
        try {
            // Генерируем случайное значение с 2 знаками после запятой
            val newValue = 90.5 + Random.nextDouble(-2.0, 2.0)
            // Округляем до 2 знаков после запятой (используем математическое округление)
            val roundedValue = (newValue * 100).toInt() / 100.0

            val trend = when {
                roundedValue > lastRate + 0.001 -> CurrencyRate.Trend.UP
                roundedValue < lastRate - 0.001 -> CurrencyRate.Trend.DOWN
                else -> CurrencyRate.Trend.NEUTRAL
            }

            _currencyRate.update {
                CurrencyRate(
                    value = roundedValue,
                    timestamp = System.currentTimeMillis(),
                    trend = trend,
                    formattedValue = formatCurrency(roundedValue)
                )
            }

            lastRate = roundedValue
        } catch (e: Exception) {
            e.printStackTrace()
            // В случае ошибки оставляем предыдущее значение
        }
    }

    private fun formatCurrency(value: Double): String {
        return try {
            // Используем DecimalFormat для форматирования с точкой
            String.format(Locale.US, "%.2f", value)
        } catch (e: Exception) {
            // Fallback форматирование
            "%.2f".format(value).replace(',', '.')
        }
    }

    // Альтернативный метод генерации без проблем с парсингом
    private fun generateNewRateSafe() {
        // Генерируем целое число и делим, чтобы избежать проблем с запятыми
        val randomInt = Random.nextInt(8850, 9250) // 88.50 - 92.50
        val newValue = randomInt / 100.0

        val trend = when {
            newValue > lastRate + 0.001 -> CurrencyRate.Trend.UP
            newValue < lastRate - 0.001 -> CurrencyRate.Trend.DOWN
            else -> CurrencyRate.Trend.NEUTRAL
        }

        _currencyRate.update {
            CurrencyRate(
                value = newValue,
                timestamp = System.currentTimeMillis(),
                trend = trend,
                formattedValue = String.format(Locale.US, "%.2f", newValue)
            )
        }

        lastRate = newValue
    }
}