package com.example.android6sem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.android6sem.ui.theme.Android6semTheme
import kotlinx.coroutines.*
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Android6semTheme{
                SocialFeedScreen()
            }
        }
    }
}

@Serializable
data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
    val avatarUrl: String
)

@Serializable
data class Comment(
    val postId: Int,
    val id: Int,
    val name: String,
    val body: String
)
@Serializable
sealed class PostState {
    object Loading : PostState()
    data class Success(val post: Post, val avatar: String, val comments: List<Comment>) : PostState()
    data class Error(val message: String) : PostState()
}

@Composable
fun SocialFeedScreen() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var postsState by remember { mutableStateOf<List<PostState>>(emptyList()) }
    var job by remember { mutableStateOf<Job?>(null) }

    fun loadPosts() {
        job?.cancel()
        job = scope.launch {
            val posts = withContext(IO) {
                val jsonAsString = context.resources
                    .openRawResource(R.raw.social_posts)
                    .bufferedReader()
                    .readText()
                Json.decodeFromString<List<Post>>(jsonAsString)
            }

            postsState = posts.map { PostState.Loading }

            posts.forEachIndexed { index, post ->
                launch {
                    try {
                        supervisorScope {
                            val avatarDeferred = async {
                                delay(700)
                                post.avatarUrl
                            }

                            val commentsDeferred = async {
                                val jsonAsString = context.resources
                                    .openRawResource(R.raw.comments)
                                    .bufferedReader()
                                    .readText()
                                val allComments = Json.decodeFromString<List<Comment>>(jsonAsString)
                                allComments.filter { it.postId == post.id }
                            }

                            val avatar = try { avatarDeferred.await() } catch (e: Exception) { "ERROR" }
                            val comments = try { commentsDeferred.await() } catch (e: Exception) { emptyList() }

                            postsState = postsState.toMutableList().also {
                                it[index] = PostState.Success(post, avatar, comments)
                            }
                        }
                    } catch (e: Exception) {
                        postsState = postsState.toMutableList().also {
                            it[index] = PostState.Error("Ошибка загрузки")
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        loadPosts()
    }


    Column {
        Button(onClick = { loadPosts() }, modifier = Modifier.padding(8.dp)) {
            Text("Обновить")
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(postsState) { state ->
                when (state) {
                    is PostState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                    }
                    is PostState.Error -> {
                        Text(state.message, modifier = Modifier.padding(16.dp))
                    }
                    is PostState.Success -> {
                        Card(modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(state.post.title)
                                Text(state.post.body)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Комментарии: ${state.comments.size}")
                                Text("Аватар: ${state.avatar}")
                            }
                        }
                    }
                }
            }
        }
    }
}


