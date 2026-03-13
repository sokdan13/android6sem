package com.example.android6sem.data.repository

import com.example.android6sem.data.local.TodoDao
import com.example.android6sem.data.model.Todo
import com.example.android6sem.data.model.TodoEntity
import com.example.android6sem.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TodoRepositoryImpl(
    private val dao: TodoDao
) : TodoRepository {

    override fun getTodos(): Flow<List<Todo>> {
        return dao.getTodos().map { list ->
            list.map {
                Todo(it.id, it.title, it.description, it.isCompleted)
            }
        }
    }

    override suspend fun addTodo(todo: Todo) {
        dao.insert(
            TodoEntity(
                id = todo.id,
                title = todo.title,
                isCompleted = todo.isCompleted,
                description = todo.description
            )
        )
    }

    override suspend fun updateTodo(todo: Todo) {
        dao.update(
            TodoEntity(
                id = todo.id,
                title = todo.title,
                isCompleted = todo.isCompleted,
                description = todo.description
            )
        )
    }

    override suspend fun deleteTodo(todo: Todo) {
        dao.delete(
            TodoEntity(
                id = todo.id,
                title = todo.title,
                isCompleted = todo.isCompleted,
                description = todo.description
            )
        )
    }
}