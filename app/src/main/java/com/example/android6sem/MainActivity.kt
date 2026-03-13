package com.example.android6sem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.example.android6sem.data.local.TodoDatabase
import com.example.android6sem.data.local.importTodosIfNeeded
import com.example.android6sem.data.preferences.SettingsDataStore
import com.example.android6sem.data.repository.TodoRepositoryImpl
import com.example.android6sem.domain.usecase.AddTodoUseCase
import com.example.android6sem.domain.usecase.DeleteTodoUseCase
import com.example.android6sem.domain.usecase.GetTodosUseCase
import com.example.android6sem.domain.usecase.UpdateTodoUseCase
import com.example.android6sem.navigation.NavGraph
import com.example.android6sem.presentation.ui.screen.TodoListScreen
import com.example.android6sem.presentation.viewmodel.TodoViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = TodoDatabase.create(this)

        val dao = db.todoDao()

        val settings = SettingsDataStore(this)

        val viewModel = TodoViewModel(dao,settings)

        lifecycleScope.launch {

            importTodosIfNeeded(this@MainActivity, dao)

        }

        setContent {

            NavGraph(viewModel)

        }
    }
}