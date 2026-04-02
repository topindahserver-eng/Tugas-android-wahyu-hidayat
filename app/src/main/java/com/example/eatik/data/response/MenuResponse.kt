package com.example.eatik.data.response

import com.google.gson.annotations.SerializedName


data class MenuResponseItem(

	@field:SerializedName("nama")
	val nama: String,

	@field:SerializedName("harga")
	val harga: Any,

	@field:SerializedName("foto")
	val foto: String,

	@field:SerializedName("kategori")
	val kategori: String,

	@field:SerializedName("id")
	val id: Int,

	@field:SerializedName("deskripsi")
	val deskripsi: String,

	@field:SerializedName("status")
	val status: String
)
data class postMakanan(
	@field:SerializedName("nama")
	val nama: String,

	@field:SerializedName("harga")
	val harga: Int,

	@field:SerializedName("deskripsi")
	val deskripsi: String,

	@field:SerializedName("foto")
	val gambarBase64: String
)
