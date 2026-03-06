package com.example.android6sem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.work.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val workManager by lazy {
        WorkManager.getInstance(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var status by remember { mutableStateOf("Ожидание") }
            var progress by remember { mutableStateOf(0f) }
            var running by remember { mutableStateOf(false) }
            var resultText by remember { mutableStateOf("") }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (running) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    enabled = !running,
                    onClick = {
                        running = true
                        resultText = ""
                        progress = 0f
                        status = "Подготовка..."

                        val compress = OneTimeWorkRequestBuilder<CompressWorker>()
                            .addTag("compress")
                            .build()

                        val watermark = OneTimeWorkRequestBuilder<WatermarkWorker>()
                            .addTag("watermark")
                            .build()

                        val upload = OneTimeWorkRequestBuilder<UploadWorker>()
                            .addTag("upload")
                            .build()

                        workManager
                            .beginUniqueWork(
                                "photo_chain",
                                ExistingWorkPolicy.REPLACE,
                                compress
                            )
                            .then(watermark)
                            .then(upload)
                            .enqueue()

                        observeWork(
                            statusSetter = { status = it },
                            progressSetter = { progress = it },
                            resultSetter = {
                                resultText = it
                                running = false
                            }
                        )
                    }
                ) {
                    Text("Начать обработку и загрузку")
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = resultText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (resultText.contains("Ошибка"))
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    private fun observeWork(
        statusSetter: (String) -> Unit,
        progressSetter: (Float) -> Unit,
        resultSetter: (String) -> Unit
    ) {
        lifecycleScope.launch {
            // Используем getWorkInfosForUniqueWork (без LiveData)
            workManager
                .getWorkInfosForUniqueWorkFlow("photo_chain")
                .collectLatest { workInfos ->
                    if (workInfos.isEmpty()) return@collectLatest

                    // Находим текущий выполняющийся WorkInfo
                    val runningWork = workInfos.firstOrNull {
                        it.state == WorkInfo.State.RUNNING
                    }

                    // Если есть выполняющийся, показываем его
                    val currentWork = runningWork ?: workInfos.last()

                    val progress = currentWork.progress.getInt("progress", 0)
                    progressSetter(progress / 100f)

                    when (currentWork.state) {
                        WorkInfo.State.RUNNING -> {
                            when {
                                currentWork.tags.contains("compress") ->
                                    statusSetter("Сжимаем фото...")
                                currentWork.tags.contains("watermark") ->
                                    statusSetter("Добавляем водяной знак...")
                                currentWork.tags.contains("upload") ->
                                    statusSetter("Загружаем в облако...")
                            }
                        }

                        WorkInfo.State.SUCCEEDED -> {
                            // Проверяем, все ли работники завершены
                            val allSucceeded = workInfos.all {
                                it.state == WorkInfo.State.SUCCEEDED
                            }

                            if (allSucceeded) {
                                // Берем результат из последнего работника (UploadWorker)
                                val uploadWork = workInfos.find {
                                    it.tags.contains("upload")
                                }
                                val result = uploadWork?.outputData?.getString("result")
                                    ?: "Готово! Фото загружено"
                                resultSetter(result)
                                statusSetter("Готово!")
                            }
                        }

                        WorkInfo.State.FAILED -> {
                            resultSetter("Ошибка обработки")
                            statusSetter("Ошибка")
                        }

                        WorkInfo.State.CANCELLED -> {
                            resultSetter("Обработка отменена")
                            statusSetter("Отменено")
                        }

                        else -> {}
                    }
                }
        }
    }
}