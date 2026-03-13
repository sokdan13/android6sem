package com.example.android6sem.domain.usecase

import com.example.android6sem.data.model.Todo
import com.example.android6sem.domain.repository.TodoRepository

class UpdateTodoUseCase(
    private val repository: TodoRepository
) {
    suspend operator fun invoke(todo: Todo) {
        repository.updateTodo(todo)
    }
}