package com.drt.agendaapp.api

import com.drt.agendaapp.model.Contact
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    @GET("api/contacts")
    fun getContacts(): Call<List<Contact>>

    @GET("api/contacts/{id}")
    fun getContact(@Path("id") id: Int): Call<Contact>

    @Multipart
    @POST("api/contacts")
    fun createContact(
        @Part("name") name: RequestBody,
        @Part("email") email: RequestBody,
        @Part("phone") phone: RequestBody,
        @Part image: MultipartBody.Part? // imagen opcional
    ): Call<Contact>

    @Multipart
    @PUT("api/contacts/{id}")
    fun updateContact(
        @Path("id") id: Int,
        @Part("name") name: RequestBody,
        @Part("email") email: RequestBody,
        @Part("phone") phone: RequestBody,
        @Part image: MultipartBody.Part? // imagen opcional
    ): Call<Contact>

    @DELETE("api/contacts/{id}")
    fun deleteContact(@Path("id") id: Int): Call<Void>

    // 🔹 Agregado para poder eliminar imágenes
    @DELETE("api/images/{id}")
    fun deleteImage(@Path("id") id: Int): Call<Void>
}
