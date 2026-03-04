package com.example.android6sem

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class CompassViewModel(application: Application) : AndroidViewModel(application) {

    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    // LiveData для UI
    private val _azimuth = MutableLiveData(0f)
    val azimuth: LiveData<Float> = _azimuth

    private val _hasSensors = MutableLiveData(accelerometer != null && magnetometer != null)
    val hasSensors: LiveData<Boolean> = _hasSensors

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // Данные сенсоров
    private var accelerometerData = FloatArray(3)
    private var magnetometerData = FloatArray(3)

    // Listener для сенсоров
    private val sensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            when (event.sensor.type) {
                Sensor.TYPE_ACCELEROMETER -> {
                    accelerometerData = event.values.clone()
                }
                Sensor.TYPE_MAGNETIC_FIELD -> {
                    magnetometerData = event.values.clone()
                }
            }
            calculateAzimuth()
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private fun calculateAzimuth() {
        val rotationMatrix = FloatArray(9)
        if (SensorManager.getRotationMatrix(rotationMatrix, null, accelerometerData, magnetometerData)) {
            val orientation = FloatArray(3)
            SensorManager.getOrientation(rotationMatrix, orientation)

            // orientation[0] содержит азимут в радианах от -π до π
            var azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
            azimuth = (azimuth + 360) % 360 // Приводим к диапазону 0-360

            _azimuth.postValue(azimuth)
        }
    }

    fun registerSensors() {
        if (_hasSensors.value == true) {
            try {
                sensorManager.registerListener(
                    sensorListener,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_GAME
                )
                sensorManager.registerListener(
                    sensorListener,
                    magnetometer,
                    SensorManager.SENSOR_DELAY_GAME
                )
                _errorMessage.postValue(null)
            } catch (e: Exception) {
                _errorMessage.postValue("Ошибка при регистрации сенсоров")
            }
        } else {
            _errorMessage.postValue("Устройство не поддерживает датчик ориентации")
        }
    }

    fun unregisterSensors() {
        sensorManager.unregisterListener(sensorListener)
    }

    fun getDirectionName(azimuth: Float): String {
        return when ((azimuth + 22.5f / 2).roundToInt() % 360) {
            in 0..22 -> "Север"
            in 23..67 -> "Северо-восток"
            in 68..112 -> "Восток"
            in 113..157 -> "Юго-восток"
            in 158..202 -> "Юг"
            in 203..247 -> "Юго-запад"
            in 248..292 -> "Запад"
            in 293..337 -> "Северо-запад"
            else -> "Север"
        }
    }

    override fun onCleared() {
        super.onCleared()
        unregisterSensors()
    }
}