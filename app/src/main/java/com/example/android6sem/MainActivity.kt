package com.example.android6sem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import kotlinx.serialization.json.Json


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val client = HttpClient(CIO) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val api = UserApi(client)
        val tokenStore = TokenDataStore(this)

        val repository = UserRepositoryImpl(api, tokenStore)

        val loginUseCase = LoginUseCase(repository)
        val getUsersUseCase = GetUsersUseCase(repository)
        val getUserDetailUseCase = GetUserDetailUseCase(repository)
        val logoutUseCase = LogoutUseCase(repository)

        setContent {

            val navController = rememberNavController()

            val loginViewModel = LoginViewModel(loginUseCase)
            val usersViewModel = UsersViewModel(getUsersUseCase)
            val detailViewModel = UserDetailViewModel(
                getUserDetailUseCase,
                logoutUseCase
            )

            NavHost(navController, "login") {

                composable("login") {

                    LoginScreen(
                        viewModel = loginViewModel,
                        onLoginSuccess = {
                            navController.navigate("users")
                        }
                    )
                }

                composable("users") {

                    UsersListScreen(
                        viewModel = usersViewModel,
                        onUserClick = {
                            navController.navigate("detail/${it.id}")
                        }
                    )
                }

                composable("detail/{id}") {

                    val id = it.arguments?.getString("id")?.toInt() ?: 0

                    UserDetailScreen(
                        viewModel = detailViewModel,
                        userId = id,
                        onLogout = {
                            navController.navigate("login") {
                                popUpTo(0)
                            }
                        }
                    )
                }
            }
        }
    }
}