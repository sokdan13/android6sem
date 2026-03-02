package com.example.android6sem

import android.app.AlarmManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var preferencesManager: PreferencesManager
    private lateinit var reminderScheduler: PillReminderScheduler

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            // Показываем сообщение, что уведомления не будут работать
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        preferencesManager = PreferencesManager(this)
        reminderScheduler = PillReminderScheduler(this)

        // Запрашиваем разрешение на уведомления для Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            MaterialTheme {
                ReminderScreen(
                    preferencesManager = preferencesManager,
                    reminderScheduler = reminderScheduler
                )
            }
        }
    }
}

@Composable
fun ReminderScreen(
    preferencesManager: PreferencesManager,
    reminderScheduler: PillReminderScheduler
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isEnabled by remember { mutableStateOf(false) }
    var nextReminderText by remember { mutableStateOf("") }

    // Загружаем состояние из DataStore
    LaunchedEffect(Unit) {
        preferencesManager.isReminderEnabled.collect { enabled ->
            isEnabled = enabled
            if (enabled) {
                nextReminderText = "Следующее напоминание: ${reminderScheduler.getNextReminderTime()}"
            } else {
                nextReminderText = "Напоминание выключено"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Индикатор состояния
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (isEnabled) Color.Green else Color.Gray)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isEnabled) "Включено" else "Выключено",
                fontSize = 18.sp
            )
        }

        // Заголовок
        Text(
            text = "Напоминание о таблетке",
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Информация о следующем напоминании
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Text(
                text = nextReminderText,
                modifier = Modifier.padding(16.dp),
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Кнопка включения/выключения
        Button(
            onClick = {
                scope.launch {
                    val newState = !isEnabled
                    preferencesManager.setReminderEnabled(newState)

                    if (newState) {
                        reminderScheduler.scheduleReminder()
                        nextReminderText = "Следующее напоминание: ${reminderScheduler.getNextReminderTime()}"
                    } else {
                        reminderScheduler.cancelReminder()
                        nextReminderText = "Напоминание выключено"
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isEnabled) Color.Red else MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = if (isEnabled) "Выключить напоминание" else "Включить напоминание",
                fontSize = 16.sp
            )
        }

        // Для Android 12+ нужно отдельно запрашивать разрешение на точные будильники
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Spacer(modifier = Modifier.height(16.dp))

            val alarmManager = context.getSystemService(AlarmManager::class.java)
            if (!alarmManager.canScheduleExactAlarms()) {
                Text(
                    text = "Разрешите точные будильники в настройках",
                    color = Color.Red,
                    fontSize = 14.sp
                )
            }
        }
    }
}