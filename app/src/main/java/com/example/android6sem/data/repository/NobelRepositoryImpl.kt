package com.example.android6sem.data.repository

import com.example.android6sem.data.api.NobelApi
import com.example.android6sem.domain.model.Laureate
import com.example.android6sem.domain.model.NobelPrize
import com.example.android6sem.domain.repository.NobelRepository

class NobelRepositoryImpl(
    private val api: NobelApi
) : NobelRepository {

    override suspend fun getLaureates(year: String?, category: String?): List<NobelPrize> {
        val response = api.getLaureates(year, category)

        return response.nobelPrizes.map { prize ->
            NobelPrize(
                year = prize.awardYear,
                category = prize.category.en,
                laureates = prize.laureates?.map { laureate ->
                    Laureate(
                        id = laureate.id,
                        name = laureate.knownName?.en ?: laureate.orgName?.en ?: "Unknown"
                    )
                } ?: emptyList(),
                motivation = prize.laureates?.firstOrNull()?.motivation?.en ?: "No motivation"
            )
        }
    }
}