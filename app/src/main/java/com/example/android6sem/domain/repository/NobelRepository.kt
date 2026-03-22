package com.example.android6sem.domain.repository

import com.example.android6sem.domain.model.NobelPrize

interface NobelRepository {
    suspend fun getLaureates(year: String?, category: String?): List<NobelPrize>
}