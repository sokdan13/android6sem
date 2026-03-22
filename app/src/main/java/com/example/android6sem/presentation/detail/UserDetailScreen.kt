package com.example.android6sem.presentation.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun UserDetailScreen(
    viewModel: UserDetailViewModel,
    userId: Int,
    onLogout: () -> Unit
) {

    val user by viewModel.user.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadUser(userId)
    }

    user?.let {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            AsyncImage(
                model = it.image,
                contentDescription = null,
                modifier = Modifier.size(150.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text("${it.firstName} ${it.lastName}")

            Text(it.email)

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    viewModel.logout(onLogout)
                }
            ) {
                Text("Выйти")
            }
        }
    }
}