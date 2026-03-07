package com.example.android6sem


import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var input by remember { mutableStateOf("") }
            val context = LocalContext.current

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Секунды") }
                )

                Button(onClick = {
                    val seconds = input.toIntOrNull() ?: 0
                    val intent = Intent(context, TimerService::class.java)
                    intent.putExtra("seconds", seconds)
                    context.startService(intent)
                }) {
                    Text("Запустить таймер")
                }
            }
        }
    }
}