package com.example.eatik.ui

import com.google.gson.annotations.SerializedName

data class DataMenu(
    @SerializedName("nama")
    val nama: String,
    @SerializedName("harga")
    val harga: Int,
    @SerializedName("deskripsi")
    val deskripsi: String,
    @SerializedName("kategori")
    val kategori: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("foto")
    val gambarBase64: String
)