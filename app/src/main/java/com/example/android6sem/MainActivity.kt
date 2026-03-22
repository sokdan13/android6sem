package com.example.android6sem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.navigation.compose.*
import com.example.android6sem.data.api.UserApi
import com.example.android6sem.data.datastore.TokenDataStore
import com.example.android6sem.data.repository.UserRepositoryImpl
import com.example.android6sem.domain.usecase.GetUserDetailUseCase
import com.example.android6sem.domain.usecase.GetUsersUseCase
import com.example.android6sem.domain.usecase.LoginUseCase
import com.example.android6sem.domain.usecase.LogoutUseCase
import com.example.android6sem.presentation.detail.UserDetailScreen
import com.example.android6sem.presentation.detail.UserDetailViewModel
import com.example.android6sem.presentation.login.LoginScreen
import com.example.android6sem.presentation.login.LoginViewModel
import com.example.android6sem.presentation.users.UsersListScreen
import com.example.android6sem.presentation.users.UsersViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.request.header

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenStore = TokenDataStore(this)

        val client = HttpClient(CIO) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }

            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.ALL
            }

            defaultRequest {
                url("https://dummyjson.com")
                header("Content-Type", "application/json")
            }

            install(Auth) {
                bearer {
                    loadTokens {
                        val token = tokenStore.getToken()
                        if (token != null) {
                            BearerTokens(token, "")
                        } else {
                            null
                        }
                    }
                }
            }
        }

        val api = UserApi(client)


        val repository = UserRepositoryImpl(api, tokenStore)

        val loginUseCase = LoginUseCase(repository)
        val getUsersUseCase = GetUsersUseCase(repository)
        val getUserDetailUseCase = GetUserDetailUseCase(repository)
        val logoutUseCase = LogoutUseCase(repository)

        setContent {

            val navController = rememberNavController()

            NavHost(navController, "login") {

                composable("login") {

                    val loginViewModel = LoginViewModel(loginUseCase)

                    LoginScreen(
                        viewModel = loginViewModel,
                        onLoginSuccess = {
                            navController.navigate("users") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    )
                }

                composable("users") {

                    val usersViewModel = UsersViewModel(
                        getUsersUseCase,
                        logoutUseCase
                    )

                    UsersListScreen(
                        viewModel = usersViewModel,
                        onUserClick = {
                            navController.navigate("detail/${it.id}")
                        },
                        onLogout = {
                            navController.navigate("login") {
                                popUpTo("users") { inclusive = true }
                            }
                        }
                    )
                }

                composable("detail/{id}") { backStackEntry ->

                    val id = backStackEntry.arguments?.getString("id")?.toInt() ?: 0

                    val detailViewModel = remember(id) {
                        UserDetailViewModel(getUserDetailUseCase, logoutUseCase)
                    }

                    UserDetailScreen(
                        viewModel = detailViewModel,
                        userId = id
                    )
                }
            }
        }
    }
}