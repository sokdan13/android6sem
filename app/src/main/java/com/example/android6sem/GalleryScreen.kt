package com.example.android6sem


import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    viewModel: GalleryViewModel = viewModel(),
    onTakePhotoClick: () -> Unit
) {
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val showExportSnackbar by viewModel.showExportSnackbar.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }


    // Показываем Snackbar при экспорте
    LaunchedEffect(showExportSnackbar) {
        if (showExportSnackbar) {
            snackbarHostState.showSnackbar("Фото добавлено в галерею")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Моя фотогалерея") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onTakePhotoClick
            ) {
                Icon(Icons.Default.Favorite, contentDescription = "Сделать фото")
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (photos.isEmpty()) {
                EmptyGalleryContent(
                    onTakePhotoClick = onTakePhotoClick
                )
            } else {
                PhotoGrid(
                    photos = photos,
                    onPhotoLongClick = { fileName ->
                        // Показываем контекстное меню
                    },
                    onExportClick = { fileName ->
                        viewModel.exportPhoto(fileName)
                    },
                    onDeleteClick = { fileName ->
                        viewModel.deletePhoto(fileName)
                    },
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun EmptyGalleryContent(
    onTakePhotoClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "У вас пока нет фото",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Сделайте первое фото, чтобы начать",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )

        Button(
            onClick = onTakePhotoClick
        ) {
            Icon(Icons.Default.Favorite, contentDescription = null)
            Text("Сделать первое фото")
        }
    }
}

@Composable
fun PhotoGrid(
    photos: List<Photo>,
    onPhotoLongClick: (String) -> Unit,
    onExportClick: (String) -> Unit,
    onDeleteClick: (String) -> Unit,
    viewModel: GalleryViewModel
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(photos) { photo ->
            PhotoThumbnail(
                photo = photo,
                onLongClick = { onPhotoLongClick(photo.fileName) },
                onExport = { onExportClick(photo.fileName) },
                onDelete = { onDeleteClick(photo.fileName) },
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun PhotoThumbnail(
    photo: Photo,
    onLongClick: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
    viewModel: GalleryViewModel
) {
    var showMenu by remember { mutableStateOf(false) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    val context = LocalContext.current

    // Загружаем уменьшенное изображение для превью
    LaunchedEffect(photo.fileName) {
        bitmap = viewModel.getBitmapForThumbnail(photo.fileName, 300)
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .clickable { /* Просмотр фото */ }
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "Фото ${photo.displayDate}",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
        }

        // Обработчик долгого нажатия
        Box(
            modifier = Modifier
                .matchParentSize()
                .combinedClickable(
                    onClick = {},
                    onLongClick = {
                        showMenu = true
                    }
                )
        )


        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("Экспорт в галерею") },
                onClick = {
                    showMenu = false
                    onExport()
                },
                leadingIcon = {
                    Icon(Icons.Default.Share, contentDescription = null)
                }
            )
            DropdownMenuItem(
                text = { Text("Удалить") },
                onClick = {
                    showMenu = false
                    onDelete()
                },
                leadingIcon = {
                    Icon(Icons.Default.Delete, contentDescription = null)
                }
            )
        }
    }
}