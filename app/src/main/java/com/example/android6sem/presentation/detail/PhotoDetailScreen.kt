package com.example.android6sem.presentation.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.android6sem.domain.model.Photo

@Composable
fun PhotoDetailScreen(
    photo: Photo,
    onDownloadClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        AsyncImage(
            model = photo.downloadUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Text("Автор: ${photo.author}")
        Text("Размер: ${photo.width} x ${photo.height}")
        Text("URL: ${photo.url}")

        Spacer(Modifier.height(16.dp))

        Button(onClick = onDownloadClick) {
            Text("Скачать фото")
        }
    }
}