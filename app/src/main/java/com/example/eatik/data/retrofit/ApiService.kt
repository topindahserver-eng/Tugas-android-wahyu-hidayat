package com.example.eatik.data.retrofit

import com.example.eatik.data.response.MenuResponseItem
import com.example.eatik.data.response.postMakanan
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface ApiService  {
    @GET("menu")
    suspend fun getMenu(): List<MenuResponseItem>

    @Multipart
    @POST("menu")
    suspend fun postMenu(
        @Part("nama") nama: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("kategori") kategori: RequestBody,
        @Part("status") status: RequestBody,
        @Part foto: MultipartBody.Part
    ): postMakanan

    @DELETE("menu/{id}")
    suspend fun deleteMenu(
        @Path("id") id : Int
    )
}
