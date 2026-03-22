package com.example.android6sem.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android6sem.domain.model.NobelPrize
import com.example.android6sem.domain.usecase.GetLaureatesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class NobelState {
    object Loading : NobelState()
    data class Success(val list: List<NobelPrize>) : NobelState()
    data class Error(val message: String) : NobelState()
}

class NobelListViewModel(
    private val useCase: GetLaureatesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<NobelState>(NobelState.Loading)
    val state: StateFlow<NobelState> = _state

    init {
        load(null, null)
    }

    fun load(year: String?, category: String?) {
        viewModelScope.launch {
            _state.value = NobelState.Loading
            try {
                val data = useCase(year, category)
                if (data.isEmpty()) {
                    _state.value = NobelState.Error("Нет данных по указанным критериям")
                } else {
                    _state.value = NobelState.Success(data)
                }
            } catch (e: Exception) {
                _state.value = NobelState.Error("Ошибка загрузки: ${e.message}")
            }
        }
    }
}