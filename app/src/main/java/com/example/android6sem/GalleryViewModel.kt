package com.example.android6sem

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PhotoRepository(application.applicationContext)

    private val _photos = MutableStateFlow<List<Photo>>(emptyList())
    val photos: StateFlow<List<Photo>> = _photos.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _showExportSnackbar = MutableStateFlow(false)
    val showExportSnackbar: StateFlow<Boolean> = _showExportSnackbar.asStateFlow()

    init {
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch {
            _isLoading.value = true
            val loadedPhotos = withContext(Dispatchers.IO) {
                repository.loadAllPhotos()
            }
            _photos.value = loadedPhotos
            _isLoading.value = false
        }
    }

    fun createCameraIntent(): Intent {
        return repository.createCameraIntent()
    }

    fun onPhotoTaken() {
        // Перезагружаем список фото после добавления нового
        loadPhotos()
    }

    fun exportPhoto(fileName: String) {
        viewModelScope.launch {
            val success = withContext(Dispatchers.IO) {
                repository.exportPhotoToGallery(fileName)
            }
            if (success) {
                _showExportSnackbar.value = true
                // Сбрасываем флаг через некоторое время
                viewModelScope.launch {
                    kotlinx.coroutines.delay(3000)
                    _showExportSnackbar.value = false
                }
            }
        }
    }

    fun deletePhoto(fileName: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deletePhoto(fileName)
            }
            loadPhotos() // Перезагружаем список
        }
    }

    fun getBitmapForThumbnail(fileName: String, size: Int): Bitmap? {
        return repository.getBitmapFromFile(fileName, size, size)
    }

    fun resetExportSnackbar() {
        _showExportSnackbar.value = false
    }
}