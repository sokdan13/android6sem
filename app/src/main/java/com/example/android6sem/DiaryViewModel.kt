package com.example.android6sem

import DiaryEntry
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DiaryViewModel(
    private val repository: DiaryRepository
) : ViewModel() {

    val entries: StateFlow<List<DiaryEntry>> = repository.entries

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun saveEntry(title: String, content: String, onComplete: (DiaryEntry?) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.saveEntry(title, content)

            _isLoading.value = false
            result.onSuccess { entry ->
                onComplete(entry)
            }.onFailure { exception ->
                _error.value = "Ошибка сохранения: ${exception.message}"
                onComplete(null)
            }
        }
    }

    fun updateEntry(oldFileName: String, title: String, content: String, onComplete: (DiaryEntry?) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.updateEntry(oldFileName, title, content)

            _isLoading.value = false
            result.onSuccess { entry ->
                onComplete(entry)
            }.onFailure { exception ->
                _error.value = "Ошибка обновления: ${exception.message}"
                onComplete(null)
            }
        }
    }

    fun deleteEntry(entry: DiaryEntry, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.deleteEntry(entry.fileName)

            _isLoading.value = false
            result.onSuccess {
                onComplete(true)
            }.onFailure { exception ->
                _error.value = "Ошибка удаления: ${exception.message}"
                onComplete(false)
            }
        }
    }

    fun getEntry(fileName: String): DiaryEntry? {
        return repository.getEntry(fileName)
    }

    fun clearError() {
        _error.value = null
    }
}