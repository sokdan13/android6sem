import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DiaryEntry(
    val fileName: String,
    val title: String,
    val content: String,
    val timestamp: Long
) {
    val formattedDate: String
        get() = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            .format(Date(timestamp))

    val preview: String
        get() = if (content.length > 40) content.substring(0, 40) + "..." else content

    companion object {
        fun fromFile(file: File): DiaryEntry? {
            return try {
                val content = file.readText()
                val lines = content.split("\n", limit = 2)
                val title = if (lines.isNotEmpty()) lines[0] else "Без названия"
                val text = if (lines.size > 1) lines[1] else ""

                val fileNameParts = file.nameWithoutExtension.split("_", limit = 2)
                val timestamp = fileNameParts[0].toLongOrNull() ?: file.lastModified()

                DiaryEntry(
                    fileName = file.name,
                    title = title,
                    content = text,
                    timestamp = timestamp
                )
            } catch (e: Exception) {
                null
            }
        }

        fun createFileName(title: String): String {
            val timestamp = System.currentTimeMillis()
            val safeTitle = title
                .take(20)
                .replace("[^a-zA-Z0-9]".toRegex(), "_")
            return if (safeTitle.isNotBlank()) {
                "${timestamp}_${safeTitle}.txt"
            } else {
                "${timestamp}_note.txt"
            }
        }

        fun formatContent(title: String, content: String): String {
            return if (title.isNotBlank()) {
                "$title\n$content"
            } else {
                "Без названия\n$content"
            }
        }
    }
}