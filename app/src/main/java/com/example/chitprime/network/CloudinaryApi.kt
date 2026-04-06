package com.example.chitprime.network

import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface CloudinaryApi {
    @Multipart
    @POST("v1_1/{cloud_name}/image/upload")
    suspend fun uploadImage(
        @Path("cloud_name") cloudName: String,
        @Part file: MultipartBody.Part,
        @Part upload_preset: MultipartBody.Part,
        @Part folder: MultipartBody.Part
    ): CloudinaryResponse
}

data class CloudinaryResponse(
    val secure_url: String,
    val public_id: String
)
