package com.example.android6sem.data.repository

import com.example.android6sem.data.api.NobelApi
import com.example.android6sem.domain.model.Laureate
import com.example.android6sem.domain.model.NobelPrize
import com.example.android6sem.domain.repository.NobelRepository

class NobelRepositoryImpl(
    private val api: NobelApi
) : NobelRepository {

    override suspend fun getLaureates(
        year: String?,
        category: String?
    ): List<NobelPrize> {

        return api.getLaureates(year, category)
    }
}