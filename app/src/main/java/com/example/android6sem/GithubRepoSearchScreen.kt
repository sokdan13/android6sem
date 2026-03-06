package com.example.android6sem

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import com.example.android6sem.R

@Composable
fun GitHubRepoSearchScreen(
    modifier: Modifier = Modifier,
    context: Context = LocalContext.current.applicationContext
) {

    val query = remember { mutableStateOf("") }
    val repositories = remember { mutableStateOf(listOf<Repository>()) }
    val scope = rememberCoroutineScope()
    val launchJob= remember { mutableStateOf<Job?>(null) }
    val isLoading = remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth()
        ) {
            SearchBar(
                modifier = Modifier.padding(16.dp),
                query = query.value,
                onQueryChange = { string ->
                    query.value = string

                    launchJob.value?.cancel().also {
                        isLoading.value = false
                    }

                    launchJob.value = scope.launch {
                        delay(1000)
                        isLoading.value = true
                        val result = async {
                            searchRepos(context, string)
                        }

                        result.await().also {
                            repositories.value = it
                            isLoading.value = false
                        }
                    }
                }
            )

            Spacer(Modifier.height(8.dp))

            if (isLoading.value) {
                LinearProgressIndicator(modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                )
                Spacer(
                    Modifier.height(8.dp)
                )
            }

            if (repositories.value.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = repositories.value,
                        key = {
                            it.id
                        }
                    ) {
                        RepoCard(
                            repository = it
                        )
                    }
                }
            } else {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Repository list is empty",
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun SearchBar(
    modifier: Modifier = Modifier,
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        modifier = modifier.fillMaxWidth(),
        value = query,
        onValueChange = onQueryChange,
        label = {
            Text(
                text = "Поиск"
            )
        }

    )
}

@Composable
fun RepoCard(
    modifier: Modifier = Modifier,
    repository: Repository
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)

    ) {
        Text(
            modifier = Modifier.padding(8.dp),
            text = repository.fullName,
            fontWeight = FontWeight.Bold
        )
        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = repository.description
        )
        Spacer(
            modifier.height(8.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = repository.stargazersCount.toString()
            )
            Text(
                text = repository.language
            )
        }
        Spacer(
            modifier.height(16.dp)
        )
    }
}

suspend fun searchRepos(context: Context, query: String): List<Repository> {
    return withContext(Dispatchers.IO) {
        delay(500)
        if (query.isNotBlank()) {
            val inputStream = context.resources.openRawResource(R.raw.github_repos)
            inputStream.use {
                val content = it.bufferedReader().use { reader ->
                    reader.readText()
                }
                Json.decodeFromString<List<Repository>>(content).filter { repository ->
                    query in repository.fullName
                }
            }

        } else {
            listOf()
    }
    }
}

@Serializable
data class Repository(
    @SerialName("id")
    val id: Int,
    @SerialName("full_name")
    val fullName: String,
    @SerialName("description")
    val description: String,
    @SerialName("stargazers_count")
    val stargazersCount: Int,
    @SerialName("language")
    val language: String
)
