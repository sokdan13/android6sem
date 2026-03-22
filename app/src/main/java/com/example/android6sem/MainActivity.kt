package com.example.android6sem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.android6sem.data.api.NobelApi
import com.example.android6sem.data.repository.NobelRepositoryImpl
import com.example.android6sem.domain.model.NobelPrize
import com.example.android6sem.domain.usecase.GetLaureatesUseCase
import com.example.android6sem.presentation.detail.NobelDetailScreen
import com.example.android6sem.presentation.list.NobelListScreen
import com.example.android6sem.presentation.list.NobelListViewModel
import com.example.android6sem.ui.theme.Android6semTheme
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.android6sem.presentation.list.CategoryMapping
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val client = HttpClient(CIO) {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                    }
                )
            }
        }

        val api = NobelApi(client)
        val repository = NobelRepositoryImpl(api)
        val useCase = GetLaureatesUseCase(repository)
        val viewModel = NobelListViewModel(useCase)

        setContent {
            Android6semTheme {
                val navController = rememberNavController()
                var selectedPrize by remember { mutableStateOf<NobelPrize?>(null) }

                var year by remember { mutableStateOf("") }
                var categoryDisplay by remember { mutableStateOf("") }

                NavHost(navController, "list") {
                    composable("list") {
                        val state by viewModel.state.collectAsState()

                        NobelListScreen(
                            state = state,
                            year = year,
                            category = categoryDisplay,
                            onYearChange = { year = it },
                            onCategoryChange = { categoryDisplay = it },
                            onFilterClick = {
                                val categoryCode = CategoryMapping.getCode(categoryDisplay)
                                viewModel.load(
                                    year.takeIf { it.isNotBlank() },
                                    categoryCode
                                )
                            },
                            onItemClick = { prize ->
                                selectedPrize = prize
                                navController.navigate("detail")
                            },
                            onRetry = {
                                year = ""
                                categoryDisplay = ""
                                viewModel.load(null, null)
                            }
                        )
                    }

                    composable("detail") {
                        selectedPrize?.let {
                            NobelDetailScreen(prize = it)
                        }
                    }
                }
            }
        }
    }
}