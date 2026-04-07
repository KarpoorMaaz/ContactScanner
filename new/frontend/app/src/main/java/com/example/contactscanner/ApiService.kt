package com.example.contactscanner

import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    @Multipart
    @POST("/upload")
    fun uploadFile(
        @Part file: MultipartBody.Part
    ): Call<UploadResponse>

    @POST("/save")
    fun saveContact(
        @Body contact: SavedContact
    ): Call<Map<String, String>>

    @GET("/contacts")
    fun getContacts(): Call<List<SavedContact>>

    @DELETE("/delete/{id}")
    fun deleteContact(
        @Path("id") id: Int
    ): Call<Map<String, String>>
}