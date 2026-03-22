package com.example.android6sem.domain.usecase

import com.example.android6sem.domain.model.NobelPrize
import com.example.android6sem.domain.repository.NobelRepository

class GetLaureatesUseCase(
    private val repository: NobelRepository
) {
    suspend operator fun invoke(year: String?, category: String?): List<NobelPrize> {
        return repository.getLaureates(year, category)
    }
}