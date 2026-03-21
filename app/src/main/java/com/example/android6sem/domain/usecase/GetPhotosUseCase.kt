package com.example.android6sem.domain.usecase

import com.example.android6sem.domain.repository.PhotoRepository

class GetPhotosUseCase(
    private val repository: PhotoRepository
) {
    suspend operator fun invoke() = repository.getPhotos()
}