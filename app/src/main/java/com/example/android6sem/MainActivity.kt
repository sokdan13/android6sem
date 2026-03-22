package com.example.android6sem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.*
import com.example.android6sem.presentation.detail.UserDetailScreen
import com.example.android6sem.presentation.login.LoginScreen
import com.example.android6sem.presentation.users.UsersListScreen


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val navController = rememberNavController()

            NavHost(
                navController = navController,
                startDestination = "login"
            ) {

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

                            navController.navigate(
                                "detail/${it.id}"
                            )
                        }
                    )
                }

                composable("detail/{id}") {

                    val id = it.arguments
                        ?.getString("id")
                        ?.toInt() ?: 0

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