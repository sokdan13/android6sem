package com.example.android6sem

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class WatermarkWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val path = inputData.getString("photo_path") ?: return Result.failure()

            // Имитация добавления водяного знака
            for (i in 1..100 step 10) {
                setProgress(workDataOf("progress" to i))
                delay(200)
            }

            val watermarkedPath = "watermarked_$path"

            Result.success(
                workDataOf("photo_path" to watermarkedPath)
            )
        } catch (e: Exception) {
            Result.failure()
        }
    }
}