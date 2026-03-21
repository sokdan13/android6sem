package com.example.android6sem.presentation.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.android6sem.domain.model.Photo

@Composable
fun PhotoListScreen(
    state: PhotoState,
    onPhotoClick: (Photo) -> Unit,
    onRetry: () -> Unit
) {

    when (state) {

        is PhotoState.Loading -> {
            Box(Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is PhotoState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRetry) {
                        Text("Повторить")
                    }
                }
            }
        }

        is PhotoState.Success -> {

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize()
            ) {

                items(state.photos) { photo ->

                    Column(
                        modifier = Modifier
                            .padding(8.dp)
                            .clickable { onPhotoClick(photo) }
                    ) {

                        AsyncImage(
                            model = photo.downloadUrl,
                            contentDescription = null,
                            modifier = Modifier.height(150.dp)
                        )

                        Text(photo.author)

                        Text("${photo.width} x ${photo.height}")
                    }
                }
            }
        }
    }
}