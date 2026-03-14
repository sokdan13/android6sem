package com.example.android6sem

import DiaryEntry
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.*

class DiaryRepository(private val context: Context) {

    private val _entries = MutableStateFlow<List<DiaryEntry>>(emptyList())
    val entries: StateFlow<List<DiaryEntry>> = _entries.asStateFlow()

    private val diaryDir: File
        get() = context.filesDir

    init {
        loadAllEntries()
    }

    // Полное сканирование папки (только при запуске)
    private fun loadAllEntries() {
        val files = diaryDir.listFiles { file -> file.extension == "txt" }
            ?.filter { it.isFile }
            ?.mapNotNull { file -> DiaryEntry.fromFile(file) }
            ?.sortedByDescending { it.timestamp }
            ?: emptyList()

        _entries.value = files
    }

    // Сохранение новой записи (без пересканирования)
    suspend fun saveEntry(title: String, content: String): Result<DiaryEntry> = withContext(Dispatchers.IO) {
        try {
            val fileName = DiaryEntry.createFileName(title)
            val file = File(diaryDir, fileName)
            val fileContent = DiaryEntry.formatContent(title, content)

            file.writeText(fileContent)

            val newEntry = DiaryEntry(
                fileName = fileName,
                title = title.ifBlank { "Без названия" },
                content = content,
                timestamp = System.currentTimeMillis()
            )

            // Добавляем в начало списка без пересканирования
            _entries.value = listOf(newEntry) + _entries.value

            Result.success(newEntry)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Обновление существующей записи
    suspend fun updateEntry(oldFileName: String, title: String, content: String): Result<DiaryEntry> = withContext(Dispatchers.IO) {
        try {
            val oldFile = File(diaryDir, oldFileName)
            if (oldFile.exists()) {
                oldFile.delete()
            }

            val fileName = DiaryEntry.createFileName(title)
            val file = File(diaryDir, fileName)
            val fileContent = DiaryEntry.formatContent(title, content)

            file.writeText(fileContent)

            val updatedEntry = DiaryEntry(
                fileName = fileName,
                title = title.ifBlank { "Без названия" },
                content = content,
                timestamp = System.currentTimeMillis()
            )

            // Обновляем список
            _entries.value = _entries.value.map { entry ->
                if (entry.fileName == oldFileName) updatedEntry else entry
            }.sortedByDescending { it.timestamp }

            Result.success(updatedEntry)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Удаление записи (без пересканирования)
    suspend fun deleteEntry(fileName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val file = File(diaryDir, fileName)
            if (file.exists()) {
                file.delete()
            }

            // Удаляем из списка без пересканирования
            _entries.value = _entries.value.filter { it.fileName != fileName }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Получение записи по имени файла
    fun getEntry(fileName: String): DiaryEntry? {
        return _entries.value.find { it.fileName == fileName }
    }
}