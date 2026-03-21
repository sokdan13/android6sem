package com.example.android6sem.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android6sem.domain.model.Photo
import com.example.android6sem.domain.usecase.GetPhotosUseCase
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed class PhotoState {
    object Loading : PhotoState()
    data class Success(val photos: List<Photo>) : PhotoState()
    data class Error(val message: String) : PhotoState()
}

class PhotoListViewModel(
    private val useCase: GetPhotosUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<PhotoState>(PhotoState.Loading)
    val state: StateFlow<PhotoState> = _state

    init {
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch {
            try {
                val photos = useCase()
                _state.value = PhotoState.Success(photos)
            } catch (e: Exception) {
                _state.value = PhotoState.Error("Ошибка загрузки")
            }
        }
    }
}