package com.example.android6sem.data.api

import com.example.android6sem.data.model.NobelResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*

class NobelApi(private val client: HttpClient) {

    suspend fun getLaureates(
        year: String?,
        category: String?
    ): NobelResponse {

        return client.get("https://api.nobelprize.org/2.1/nobelPrizes") {

            parameter("limit", 25)
            parameter("offset", 0)

            year?.let { parameter("nobelPrizeYear", it) }
            category?.let { parameter("nobelPrizeCategory", it) }

        }.body()
    }
}