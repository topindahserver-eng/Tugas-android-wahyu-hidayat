package com.example.eatik.ui

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ProfileViewModel : ViewModel() {
    private val _name = MutableLiveData<String>("Nama Lengkap Kamu")
    val name: LiveData<String> = _name

    private val _email = MutableLiveData<String>("user@email.com")
    val email: LiveData<String> = _email

    private val _phone = MutableLiveData<String>("+62 812 3456 789")
    val phone: LiveData<String> = _phone

    private val _address = MutableLiveData<String>("Jl. Sudirman No. 10, Jakarta")
    val address: LiveData<String> = _address

    private val _imageUri = MutableLiveData<Uri?>()
    val imageUri: LiveData<Uri?> = _imageUri

    fun updateProfile(newName: String, newEmail: String, newPhone: String, newAddress: String, newUri: Uri?) {
        _name.value = newName
        _email.value = newEmail
        _phone.value = newPhone
        _address.value = newAddress
        if (newUri != null) {
            _imageUri.value = newUri
        }
    }
}
