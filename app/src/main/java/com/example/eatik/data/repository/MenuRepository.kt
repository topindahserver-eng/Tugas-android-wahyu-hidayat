package com.example.eatik.data.repository

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import androidx.lifecycle.map
import com.example.eatik.data.local.entity.MenuEntity
import com.example.eatik.data.local.room.MenuDao
import com.example.eatik.data.response.postMakanan
import com.example.eatik.data.retrofit.ApiService
import kotlinx.coroutines.Dispatchers
import okhttp3.MultipartBody
import okhttp3.RequestBody

class MenuRepository(
    private val apiService: ApiService,
    private val menuDao: MenuDao
) {

    fun getMenu(): LiveData<Result<List<MenuEntity>>> = liveData(Dispatchers.IO) {
        emit(Result.Loading)
        try {
            val response = apiService.getMenu()
            val menuList = response.map {
                MenuEntity(
                    it.id,
                    it.nama,
                    it.harga.toString(),
                    it.foto,
                    it.kategori,
                    it.deskripsi,
                    it.status
                )
            }
            menuDao.deleteAll()
            menuDao.insertMenu(menuList)
        } catch (e: Exception) {
            Log.e("MenuRepository", "getMenu: ${e.message}")
            emit(Result.Error(e.message.toString()))
        }
        val localData: LiveData<Result<List<MenuEntity>>> = menuDao.getMenu().map { Result.Success(it) }
        emitSource(localData)
    }

    suspend fun postMenu(
        nama: RequestBody,
        harga: RequestBody,
        deskripsi: RequestBody,
        kategori: RequestBody,
        status: RequestBody,
        foto: MultipartBody.Part
    ): Result<postMakanan> {
        return try {
            val response = apiService.postMenu(nama, harga, deskripsi, kategori, status, foto)
            Result.Success(response)
        } catch (e: Exception) {
            Result.Error(e.message.toString())
        }
    }

    suspend fun deleteMenu(id: Int): Result<Unit> {
        return try {
            apiService.deleteMenu(id)
            menuDao.deleteById(id)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message.toString())
        }
    }

    companion object {
        @Volatile
        private var instance: MenuRepository? = null
        fun getInstance(
            apiService: ApiService,
            menuDao: MenuDao
        ): MenuRepository =
            instance ?: synchronized(this) {
                instance ?: MenuRepository(apiService, menuDao)
            }.also { instance = it }
    }
}

sealed class Result<out R> private constructor() {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val error: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}
