package com.example.android6sem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.android6sem.ui.theme.Android6semTheme
import kotlinx.coroutines.*
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.concurrent.atomic.AtomicLong

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Android6semTheme {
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

sealed class PostState {
    object Loading : PostState()
    data class Success(val post: Post, val avatar: String, val comments: List<Comment>) : PostState()
    data class Error(val message: String) : PostState()
}

// Класс для хранения состояния с уникальным ключом
data class PostItem(
    val state: PostState,
    val key: String = "${System.currentTimeMillis()}_${(Math.random() * 1000000).toInt()}"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialFeedScreen() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var postItems by remember { mutableStateOf<List<PostItem>>(emptyList()) }
    var job by remember { mutableStateOf<Job?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    fun loadPosts() {
        job?.cancel()
        isRefreshing = true

        job = scope.launch {
            try {
                val posts = withContext(IO) {
                    delay(1000) // Имитация загрузки
                    val jsonAsString = context.resources
                        .openRawResource(R.raw.social_posts)
                        .bufferedReader()
                        .readText()
                    Json.decodeFromString<List<Post>>(jsonAsString)
                }

                // Создаем Loading элементы с уникальными ключами
                postItems = posts.map {
                    PostItem(PostState.Loading)
                }

                posts.forEachIndexed { index, post ->
                    launch {
                        try {
                            supervisorScope {
                                val avatarDeferred = async {
                                    delay(500 + (index * 100).toLong()) // Разное время загрузки
                                    post.avatarUrl
                                }

                                val commentsDeferred = async {
                                    delay(800) // Имитация загрузки
                                    val jsonAsString = context.resources
                                        .openRawResource(R.raw.comments)
                                        .bufferedReader()
                                        .readText()
                                    val allComments = Json.decodeFromString<List<Comment>>(jsonAsString)
                                    allComments.filter { it.postId == post.id }
                                }

                                val avatar = try {
                                    avatarDeferred.await()
                                } catch (e: Exception) {
                                    "error"
                                }

                                val comments = try {
                                    commentsDeferred.await()
                                } catch (e: Exception) {
                                    emptyList()
                                }

                                postItems = postItems.toMutableList().also {
                                    it[index] = PostItem(PostState.Success(post, avatar, comments))
                                }
                            }
                        } catch (e: Exception) {
                            postItems = postItems.toMutableList().also {
                                it[index] = PostItem(PostState.Error("Ошибка загрузки"))
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                // Ошибка загрузки постов
                postItems = listOf(PostItem(PostState.Error("Не удалось загрузить посты")))
            } finally {
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadPosts()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Социальная лента") },
                actions = {
                    IconButton(
                        onClick = { loadPosts() },
                        enabled = !isRefreshing
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(8.dp)
        ) {
            items(
                items = postItems,
                key = { it.key } // Используем уникальный ключ из PostItem
            ) { item ->
                when (val state = item.state) {
                    is PostState.Loading -> {
                        PostCardSkeleton()
                    }
                    is PostState.Error -> {
                        ErrorCard(message = state.message)
                    }
                    is PostState.Success -> {
                        PostCard(
                            post = state.post,
                            avatar = state.avatar,
                            comments = state.comments
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PostCard(
    post: Post,
    avatar: String,
    comments: List<Comment>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Заголовок с аватаркой
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Аватарка
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (avatar == "error") Color.Gray else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    if (avatar == "error") {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White
                        )
                    } else {
                        Image(
                            painter = rememberAsyncImagePainter(avatar),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Имя пользователя и заголовок
                Column {
                    Text(
                        text = "User ${post.userId}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = post.title,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Текст поста
            Text(
                text = post.body,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 48.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Комментарии
            CommentsSection(comments)
        }
    }
}

@Composable
fun CommentsSection(comments: List<Comment>) {
    var showAllComments by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            // Заголовок с количеством комментариев
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Icon(
                    Icons.Default.Email,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Комментарии (${comments.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (comments.isEmpty()) {
                // Плейсхолдер если нет комментариев
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Нет комментариев",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Показываем комментарии
                val commentsToShow = if (showAllComments) comments else comments.take(2)

                commentsToShow.forEach { comment ->
                    CommentItem(comment)
                }

                // Если комментариев больше 2 и не показываем все
                if (comments.size > 2 && !showAllComments) {
                    TextButton(
                        onClick = { showAllComments = true },
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = "Показать все ${comments.size} комментариев",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Если показываем все и их много
                if (showAllComments && comments.size > 5) {
                    TextButton(
                        onClick = { showAllComments = false },
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = "Скрыть",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CommentItem(comment: Comment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            Icons.Default.Person,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(4.dp))
        Column {
            Text(
                text = comment.name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = comment.body,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PostCardSkeleton() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Скелетон аватарки
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    // Скелетон имени
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(12.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(4.dp)
                            )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    // Скелетон заголовка
                    Box(
                        modifier = Modifier
                            .width(150.dp)
                            .height(16.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(4.dp)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Скелетон текста
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(4.dp)
                    )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(14.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}

@Composable
fun ErrorCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}