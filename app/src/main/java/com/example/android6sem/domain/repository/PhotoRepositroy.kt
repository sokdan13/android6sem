package com.example.android6sem.domain.repository

import com.example.android6sem.domain.model.Photo

interface PhotoRepository {
    suspend fun getPhotos(): List<Photo>
}