package com.example.android6sem.data.api

import com.example.photocatalog.data.model.PhotoDto
import retrofit2.http.GET

interface PhotoApi {

    @GET("v2/list")
    suspend fun getPhotos(): List<PhotoDto>
}