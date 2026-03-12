package com.example.android6sem


import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Photo(
    val fileName: String,
    val filePath: String,
    val dateTaken: Long
) {
    val displayDate: String
        get() = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(dateTaken))

    companion object {
        fun fromFile(file: File): Photo? {
            return try {
                val fileName = file.name
                // Парсим дату из имени файла IMG_20250312_143022.jpg
                val datePart = fileName.removePrefix("IMG_").removeSuffix(".jpg")
                val date = try {
                    SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).parse(datePart)?.time ?: file.lastModified()
                } catch (e: Exception) {
                    file.lastModified()
                }

                Photo(
                    fileName = fileName,
                    filePath = file.absolutePath,
                    dateTaken = date
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}