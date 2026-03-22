package com.example.android6sem.presentation.users

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.android6sem.domain.model.User

@Composable
fun UsersListScreen(
    viewModel: UsersViewModel,
    onUserClick: (User) -> Unit
) {

    val state by viewModel.state.collectAsState()

    when (state) {

        is UsersState.Loading -> {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is UsersState.Error -> {

            val message = (state as UsersState.Error).message

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {

                Text(message)

                Button(
                    onClick = { viewModel.loadUsers() }
                ) {
                    Text("Повторить")
                }
            }
        }

        is UsersState.Success -> {

            val users = (state as UsersState.Success).users

            LazyColumn {

                items(users) { user ->

                    UserItem(user) {
                        onUserClick(user)
                    }
                }
            }
        }
    }
}

@Composable
fun UserItem(
    user: User,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp)
    ) {

        AsyncImage(
            model = user.image,
            contentDescription = null,
            modifier = Modifier.size(64.dp)
        )

        Spacer(Modifier.width(16.dp))

        Column {

            Text("${user.firstName} ${user.lastName}")

            Text(user.username)

            Text(user.email)
        }
    }
}