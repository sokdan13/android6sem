package com.example.android6sem

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class CompressWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            // Имитация сжатия с прогрессом
            for (i in 1..100 step 10) {
                setProgress(workDataOf("progress" to i))
                delay(200)
            }

            val compressedPath = "compressed_photo_${System.currentTimeMillis()}.jpg"

            Result.success(
                workDataOf("photo_path" to compressedPath)
            )
        } catch (e: Exception) {
            Result.failure()
        }
    }
}