package com.example.android6sem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.AndroidViewModel
import com.example.android6sem.navigation.DiaryNavGraph
import com.example.android6sem.ui.theme.Android6semTheme

class MainActivity : ComponentActivity() {

    private val diaryRepository: DiaryRepository by lazy {
        DiaryRepository(applicationContext)
    }


    private val diaryViewModel: DiaryViewModel by lazy {
        DiaryViewModel(diaryRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Android6semTheme() {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DiaryNavGraph(viewModel = diaryViewModel)
                }
            }
        }
    }
}