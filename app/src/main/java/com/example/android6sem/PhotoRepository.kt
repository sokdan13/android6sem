package com.example.android6sem

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PhotoRepository(private val context: Context) {

    private val photoDir: File = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!

    init {
        // Создаем директорию, если её нет
        if (!photoDir.exists()) {
            photoDir.mkdirs()
        }
    }

    fun loadAllPhotos(): List<Photo> {
        return photoDir.listFiles { file ->
            file.isFile && file.name.endsWith(".jpg") && file.name.startsWith("IMG_")
        }?.mapNotNull { file ->
            Photo.fromFile(file)
        }?.sortedByDescending { it.dateTaken } ?: emptyList()
    }

    fun createCameraIntent(): Intent {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "IMG_${timeStamp}.jpg"
        val photoFile = File(photoDir, fileName)

        val photoURI = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )

        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
        cameraIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

        return cameraIntent
    }

    fun getPhotoFile(fileName: String): File {
        return File(photoDir, fileName)
    }

    fun exportPhotoToGallery(fileName: String): Boolean {
        return try {
            val sourceFile = File(photoDir, fileName)
            if (!sourceFile.exists()) return false

            // Для Android 10+ используем MediaStore
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MyPhotoGallery")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

                uri?.let {
                    resolver.openOutputStream(it)?.use { outputStream ->
                        sourceFile.inputStream().use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }

                    contentValues.clear()
                    contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(it, contentValues, null, null)

                    // Сканируем файл, чтобы он появился в галерее
                    val mediaScanIntent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                    mediaScanIntent.data = Uri.fromFile(sourceFile)
                    context.sendBroadcast(mediaScanIntent)

                    true
                } ?: false
            } else {
                // Для старых версий Android
                val destinationDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val destFile = File(destinationDir, "MyPhotoGallery/$fileName")
                destFile.parentFile?.mkdirs()

                sourceFile.copyTo(destFile, overwrite = true)

                // Сканируем файл
                val mediaScanIntent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                mediaScanIntent.data = Uri.fromFile(destFile)
                context.sendBroadcast(mediaScanIntent)

                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun deletePhoto(fileName: String): Boolean {
        val file = File(photoDir, fileName)
        return file.delete()
    }

    fun getBitmapFromFile(fileName: String, maxWidth: Int, maxHeight: Int): Bitmap? {
        val file = File(photoDir, fileName)
        if (!file.exists()) return null

        return try {
            // Сначала получаем размеры изображения
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(file.absolutePath, options)

            // Вычисляем sample size
            val scale = calculateInSampleSize(options, maxWidth, maxHeight)

            // Декодируем с нужным размером
            val finalOptions = BitmapFactory.Options().apply {
                inSampleSize = scale
            }
            BitmapFactory.decodeFile(file.absolutePath, finalOptions)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.run { outHeight to outWidth }
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2

            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }

        return inSampleSize
    }
}