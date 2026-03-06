package com.example.android6sem

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.*
import kotlin.random.Random

class RandomNumberService : Service() {

    private val binder = RandomBinder()
    private var currentNumber = 0

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    inner class RandomBinder : Binder() {
        fun getService(): RandomNumberService = this@RandomNumberService
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun onCreate() {
        super.onCreate()

        serviceScope.launch {
            while (isActive) {
                delay(1000)
                currentNumber = Random.nextInt(0, 101)
            }
        }
    }

    fun getRandomNumber(): Int {
        return currentNumber
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}