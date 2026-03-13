package com.example.android6sem.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import com.example.android6sem.data.model.TodoEntity
import com.example.android6sem.presentation.ui.screen.AddTodoScreen
import com.example.android6sem.presentation.ui.screen.EditTodoScreen
import com.example.android6sem.presentation.ui.screen.TodoListScreen
import com.example.android6sem.presentation.viewmodel.TodoViewModel

sealed class Screen {
    object TodoList : Screen()
    object AddTodo : Screen()
    data class EditTodo(val todo: TodoEntity) : Screen()
}

@Composable
fun NavGraph(viewModel: TodoViewModel) {


    var currentScreen by remember { mutableStateOf<Screen>(Screen.TodoList) }

    BackHandler(
        enabled = currentScreen !is Screen.TodoList
    ) {
        when (currentScreen) {
            is Screen.AddTodo, is Screen.EditTodo -> {
                currentScreen = Screen.TodoList
            }
            else -> {  }
        }
    }

    when (currentScreen) {
        is Screen.TodoList -> {
            TodoListScreen(
                viewModel = viewModel,
                onAddClick = { currentScreen = Screen.AddTodo },
                onEditClick = { todo -> currentScreen = Screen.EditTodo(todo) }
            )
        }
        is Screen.AddTodo -> {
            AddTodoScreen(
                viewModel = viewModel,
                onClose = { currentScreen = Screen.TodoList }
            )
        }
        is Screen.EditTodo -> {
            val todo = (currentScreen as Screen.EditTodo).todo
            EditTodoScreen(
                viewModel = viewModel,
                todo = todo,
                onClose = { currentScreen = Screen.TodoList },
                onDelete = {
                    viewModel.delete(todo)
                    currentScreen = Screen.TodoList
                }
            )
        }
    }
}