package com.example.android6sem.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android6sem.data.local.TodoDao
import com.example.android6sem.data.model.TodoEntity
import com.example.android6sem.data.preferences.SettingsDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodoViewModel(
    private val dao: TodoDao,
    private val settings: SettingsDataStore
) : ViewModel() {

    val coloredCompleted = settings.colorEnabled
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(),
            false
        )

    val todos = dao.getTodos()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(),
            emptyList()
        )

    fun add(title: String, description: String) {

        viewModelScope.launch {

            dao.insert(
                TodoEntity(
                    id = 0,
                    title = title,
                    description = description,
                    isCompleted = false
                )
            )

        }
    }

    fun toggle(todo: TodoEntity) {

        viewModelScope.launch {

            dao.update(
                todo.copy(
                    isCompleted = !todo.isCompleted
                )
            )

        }
    }

    fun update(todo: TodoEntity) {
        viewModelScope.launch {
            dao.update(todo)
        }
    }
    fun delete(todo: TodoEntity) {

        viewModelScope.launch {
            dao.delete(todo)
        }
    }

    fun setColoredCompleted(value: Boolean) {

        viewModelScope.launch {
            settings.setColor(value)
        }

    }
}