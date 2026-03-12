package com.example.android6sem

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import java.io.File

class DiaryViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext

    var entries = mutableStateListOf<DiaryEntry>()
        private set

    init {
        loadEntries()
    }

    private fun loadEntries() {

        val dir = context.filesDir
        val files = dir.listFiles() ?: return

        entries.clear()

        files.forEach { file ->

            if (!file.isFile) return@forEach   // <-- ВАЖНО

            val text = file.readText()

            val preview = text.take(40)

            val name = file.name
            val timestamp = name.substringBefore("_").toLongOrNull() ?: 0

            entries.add(
                DiaryEntry(
                    fileName = name,
                    title = name.substringAfter("_").removeSuffix(".txt"),
                    text = preview,
                    date = timestamp
                )
            )
        }
    }

    fun saveEntry(title: String, text: String) {

        val timestamp = System.currentTimeMillis()
        val safeTitle = title.replace(" ", "_")

        val fileName = if (title.isBlank())
            "${timestamp}.txt"
        else
            "${timestamp}_${safeTitle}.txt"

        val file = File(context.filesDir, fileName)

        file.writeText(text)

        val entry = DiaryEntry(
            fileName = fileName,
            title = title,
            text = text.take(40),
            date = timestamp
        )

        entries.add(0, entry)
    }

    fun deleteEntry(fileName: String) {

        val file = File(context.filesDir, fileName)

        if (file.exists()) {
            file.delete()
        }

        entries.removeAll { it.fileName == fileName }
    }

    fun readEntry(fileName: String): String {
        val file = File(context.filesDir, fileName)
        return if (file.exists()) file.readText() else ""
    }
}