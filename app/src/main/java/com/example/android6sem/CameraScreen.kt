package com.example.android6sem

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File

@Composable
fun CameraScreen(
    viewModel: GalleryViewModel,
    onPhotoTaken: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var isCameraLaunched by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            viewModel.onPhotoTaken()
            onPhotoTaken()
        } else {
            onCancel()
        }
    }

    LaunchedEffect(Unit) {
        if (!isCameraLaunched) {
            val intent = viewModel.createCameraIntent()
            val uri = intent.getParcelableExtra<Uri>(android.provider.MediaStore.EXTRA_OUTPUT)

            if (uri != null) {
                cameraLauncher.launch(uri)
                isCameraLaunched = true
            } else {
                onCancel()
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
        Text("Открываем камеру...", modifier = Modifier.align(Alignment.BottomCenter))
    }
}