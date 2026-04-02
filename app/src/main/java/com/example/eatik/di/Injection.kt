package com.example.eatik.di

import android.content.Context
import com.example.eatik.data.local.room.MenuDatabase
import com.example.eatik.data.repository.MenuRepository
import com.example.eatik.data.retrofit.ApiConfig

object Injection {
    fun provideRepository(context: Context): MenuRepository {
        val apiService = ApiConfig.getApiService()
        val database = MenuDatabase.getInstance(context)
        val dao = database.menuDao()
        return MenuRepository.getInstance(apiService, dao)
    }
}
