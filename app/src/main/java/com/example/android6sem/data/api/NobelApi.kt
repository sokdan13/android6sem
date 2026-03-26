package com.example.android6sem.data.api

import com.example.android6sem.data.model.NobelResponse
import com.example.android6sem.domain.model.NobelPrize
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*

class NobelApi(private val client: HttpClient) {

    private val baseUrl = "http://192.168.1.12:8080"

    suspend fun getLaureates(
        year: String?,
        category: String?
    ): List<NobelPrize> {

        return client.get("$baseUrl/prizes") {

            year?.let { parameter("year", it) }
            category?.let { parameter("category", it) }

        }.body()
    }
}