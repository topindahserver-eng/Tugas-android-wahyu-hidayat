package com.example.eatik.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class AboutViewModel : ViewModel() {

    private val _appName = MutableLiveData<String>()
    val appName: LiveData<String> = _appName

    private val _appVersion = MutableLiveData<String>()
    val appVersion: LiveData<String> = _appVersion

    private val _appDescription = MutableLiveData<String>()
    val appDescription: LiveData<String> = _appDescription

    private val _developerName = MutableLiveData<String>()
    val developerName: LiveData<String> = _developerName

    init {
        loadAboutData()
    }

    private fun loadAboutData() {
        _appName.value = "Eatik"
        _appVersion.value = "Versi 1.0.0"
        _appDescription.value = "Eatik adalah aplikasi manajemen menu makanan yang memudahkan pengguna untuk melihat, menambah, dan mengelola daftar menu secara real-time melalui integrasi API."
        _developerName.value = "Team Eatik"
    }
}