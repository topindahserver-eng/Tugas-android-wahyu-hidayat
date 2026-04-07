package com.example.eatik.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eatik.data.local.entity.MenuEntity
import com.example.eatik.data.repository.MenuRepository
import com.example.eatik.data.repository.Result
import com.example.eatik.utils.Event
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class MenuViewModel(private val repository: MenuRepository) : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _message = MutableLiveData<Event<String>>()
    val message: LiveData<Event<String>> = _message

    // Tambahkan properti ini agar bisa di-observe oleh fragment
    val menuItems: LiveData<Result<List<MenuEntity>>> = repository.getMenu()

    fun getMenu(): LiveData<Result<List<MenuEntity>>> = repository.getMenu()

    fun postMenu(context: Context, nama: String, harga: Int, deskripsi: String, kategori: String, status: String, imageUri: Uri) {
        _isLoading.value = true

        val namaBody = nama.toRequestBody("text/plain".toMediaType())
        val hargaBody = harga.toString().toRequestBody("text/plain".toMediaType())
        val deskripsiBody = deskripsi.toRequestBody("text/plain".toMediaType())
        val kategoriBody = kategori.toRequestBody("text/plain".toMediaType())
        val statusBody = status.toRequestBody("text/plain".toMediaType())

        val imageFile = uriToFile(imageUri, context)
        val requestImageFile = imageFile.asRequestBody("image/jpeg".toMediaType())
        val multipartBody = MultipartBody.Part.createFormData(
            "foto",
            imageFile.name,
            requestImageFile
        )

        viewModelScope.launch {
            val result = repository.postMenu(namaBody, hargaBody, deskripsiBody, kategoriBody, statusBody, multipartBody)
            _isLoading.value = false
            when (result) {
                is Result.Success -> _message.value = Event("Menu berhasil ditambahkan")
                is Result.Error -> _message.value = Event("Gagal: ${result.error}")
                is Result.Loading -> {}
            }
        }
    }

    private fun uriToFile(selectedImg: Uri, context: Context): File {
        val contentResolver = context.contentResolver
        val myFile = File.createTempFile("temp_image", ".jpg", context.cacheDir)

        val inputStream = contentResolver.openInputStream(selectedImg) as InputStream
        val outputStream = FileOutputStream(myFile)
        val buf = ByteArray(1024)
        var len: Int
        while (inputStream.read(buf).also { len = it } > 0) outputStream.write(buf, 0, len)
        outputStream.close()
        inputStream.close()

        return myFile
    }

    fun deleteMenu(id: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.deleteMenu(id)
            _isLoading.value = false
            when (result) {
                is Result.Success -> _message.value = Event("Menu berhasil dihapus")
                is Result.Error -> _message.value = Event("Gagal menghapus: ${result.error}")
                is Result.Loading -> {}
            }
        }
    }
}
