package com.example.android6sem.data.repository

import com.example.android6sem.data.api.PhotoApi
import com.example.android6sem.domain.repository.PhotoRepository
import com.example.android6sem.domain.model.Photo

class PhotoRepositoryImpl(
    private val api: PhotoApi
) : PhotoRepository {

    override suspend fun getPhotos(): List<Photo> {
        return api.getPhotos().map {
            Photo(
                id = it.id,
                author = it.author,
                width = it.width,
                height = it.height,
                url = it.url,
                downloadUrl = it.download_url
            )
        }
    }
}