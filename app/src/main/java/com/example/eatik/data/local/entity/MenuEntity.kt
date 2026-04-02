package com.example.eatik.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menu")
data class MenuEntity(
    @PrimaryKey
    val id: Int,
    val nama: String,
    val harga: String,
    val foto: String,
    val kategori: String,
    val deskripsi: String,
    val status: String
)
