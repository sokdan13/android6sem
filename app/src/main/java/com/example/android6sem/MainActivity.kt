package com.example.android6sem

import android.content.*
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

class MainActivity : ComponentActivity() {

    private var service: RandomNumberService? = null
    private var bound = false

    private var number by mutableStateOf(0)

    private val activityScope = CoroutineScope(Dispatchers.Main)

    private val connection = object : ServiceConnection {

        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val randomBinder = binder as RandomNumberService.RandomBinder
            service = randomBinder.getService()
            bound = true

            startUpdatingNumber()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            bound = false
            service = null
        }
    }

    private fun startUpdatingNumber() {
        activityScope.launch {
            while (bound) {
                number = service?.getRandomNumber() ?: 0
                delay(1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = number.toString(),
                        style = MaterialTheme.typography.displayLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(onClick = {

                        val intent = Intent(this@MainActivity, RandomNumberService::class.java)
                        bindService(intent, connection, Context.BIND_AUTO_CREATE)

                    }) {
                        Text("Подключиться")
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(onClick = {

                        if (bound) {
                            unbindService(connection)
                            bound = false
                        }

                    }) {
                        Text("Отключиться")
                    }
                }
            }
        }
    }

    override fun onDestroy() {

        if (bound) {
            unbindService(connection)
        }

        super.onDestroy()
    }
}