package com.example.android6sem.domain.usecase

import com.example.android6sem.domain.repository.TodoRepository

class GetTodosUseCase(
    private val repository: TodoRepository
) {
    operator fun invoke() = repository.getTodos()
}