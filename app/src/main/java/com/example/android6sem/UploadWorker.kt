package com.example.android6sem

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class UploadWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val path = inputData.getString("photo_path") ?: return Result.failure()

            // Имитация загрузки с прогрессом
            for (i in 1..100 step 10) {
                setProgress(workDataOf("progress" to i))
                delay(200)
            }

            Result.success(
                workDataOf("result" to "Готово! Фото загружено: $path")
            )
        } catch (e: Exception) {
            Result.failure()
        }
    }
}