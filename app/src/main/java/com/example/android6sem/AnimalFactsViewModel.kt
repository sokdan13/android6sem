package com.example.android6sem

// AnimalFactsViewModel.kt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

sealed class FactState {
    object Idle : FactState()
    object Loading : FactState()
    data class Success(val fact: AnimalFact) : FactState()
    data class Error(val message: String) : FactState()
}

class AnimalFactsViewModel : ViewModel() {

    private val repository = AnimalFactsRepository()

    private val _factState = MutableStateFlow<FactState>(FactState.Idle)
    val factState: StateFlow<FactState> = _factState.asStateFlow()

    private val _lastFact = MutableStateFlow<AnimalFact?>(null)
    val lastFact: StateFlow<AnimalFact?> = _lastFact.asStateFlow()

    fun generateNewFact() {
        viewModelScope.launch {
            repository.getRandomFact()
                .onStart {
                    _factState.value = FactState.Loading
                }
                .catch { exception ->
                    _factState.value = FactState.Error("Ошибка загрузки: ${exception.message}")
                }
                .collect { fact ->
                    _factState.value = FactState.Success(fact)
                    _lastFact.value = fact
                }
        }
    }
}