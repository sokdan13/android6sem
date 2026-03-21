package com.example.android6sem

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.navigation.compose.*
import com.example.android6sem.data.api.PhotoApi
import com.example.android6sem.data.repository.PhotoRepositoryImpl
import com.example.android6sem.domain.model.Photo
import com.example.android6sem.domain.usecase.GetPhotosUseCase
import com.example.android6sem.presentation.detail.PhotoDetailScreen
import com.example.android6sem.presentation.list.PhotoListScreen
import com.example.android6sem.presentation.list.PhotoListViewModel
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.InputStream

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val retrofit = Retrofit.Builder()
            .baseUrl("https://picsum.photos/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(PhotoApi::class.java)


        val repository = PhotoRepositoryImpl(api)
        val useCase = GetPhotosUseCase(repository)
        val viewModel = PhotoListViewModel(useCase)

        setContent {

            val navController = rememberNavController()

            var selectedPhoto by remember { mutableStateOf<Photo?>(null) }

            val createFileLauncher =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("image/jpeg")
                ) { uri: Uri? ->

                    uri?.let { fileUri ->

                        selectedPhoto?.let { photo ->

                            val client = OkHttpClient()

                            val request = Request.Builder()
                                .url(photo.downloadUrl)
                                .build()

                            Thread {

                                val response = client.newCall(request).execute()
                                val inputStream: InputStream? = response.body?.byteStream()

                                inputStream?.let { input ->

                                    contentResolver.openOutputStream(fileUri)?.use { output ->
                                        input.copyTo(output)
                                    }

                                }

                            }.start()
                        }
                    }
                }

            NavHost(
                navController = navController,
                startDestination = "list"
            ) {

                composable("list") {

                    val state by viewModel.state.collectAsState()

                    PhotoListScreen(
                        state = state,
                        onRetry = { viewModel.loadPhotos() },

                        onPhotoClick = { photo ->

                            selectedPhoto = photo

                            navController.navigate("detail")
                        }
                    )
                }

                composable("detail") {

                    selectedPhoto?.let { photo ->

                        PhotoDetailScreen(
                            photo = photo,

                            onDownloadClick = {
                                createFileLauncher.launch("photo_${photo.id}.jpg")
                            }
                        )
                    }
                }
            }
        }
    }
}