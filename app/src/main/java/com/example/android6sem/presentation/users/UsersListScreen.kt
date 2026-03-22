package com.example.android6sem.presentation.users

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.android6sem.domain.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersListScreen(
    viewModel: UsersViewModel,
    onUserClick: (User) -> Unit,
    onLogout: () -> Unit
) {

    val state by viewModel.state.collectAsState()


    Scaffold(

        topBar = {

            TopAppBar(

                title = { Text("Пользователи") },

                actions = {

                    TextButton(
                        onClick = {
                            viewModel.logout(onLogout)
                        }
                    ) {
                        Text("Выйти")
                    }
                }
            )
        }

    ) { padding ->

        when (state) {

            is UsersState.Loading -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is UsersState.Error -> {

                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.Center
                ) {

                    Text((state as UsersState.Error).message)

                    Button(
                        onClick = { viewModel.loadUsers() }
                    ) {
                        Text("Повторить")
                    }
                }
            }

            is UsersState.Success -> {

                val users = (state as UsersState.Success).users

                LazyColumn(
                    modifier = Modifier.padding(padding)
                ) {

                    items(users) { user ->

                        UserItem(user) {
                            onUserClick(user)
                        }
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
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
        )

        Spacer(Modifier.width(16.dp))

        Column {

            Text(
                text = "${user.firstName} ${user.lastName}",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = user.username,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = user.email,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}