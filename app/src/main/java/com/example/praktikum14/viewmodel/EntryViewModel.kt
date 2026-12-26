package com.example.praktikum14.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.praktikum14.modeldata.DetailSiswa
import com.example.praktikum14.modeldata.UIStateSiswa
import com.example.praktikum14.modeldata.toDataSiswa
import com.example.praktikum14.repositori.RepositorySiswa

class EntryViewModel(private val repositorySiswa: RepositorySiswa) : ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    /* Fungsi untuk memvalidasi input */
    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa =
            UIStateSiswa(detailSiswa = detailSiswa, isEntryValid = validasiInput(detailSiswa))
    }

    /* Fungsi untuk menyimpan data yang di-entry */
    suspend fun addSiswa(): Boolean {
        if (!validasiInput()) return false
        return try {
            repositorySiswa.postDataSiswa(uiStateSiswa.detailSiswa.toDataSiswa())
            println("Sukses Simpan Data")
            true
        } catch (e: Exception) {
            println("Gagal Simpan Data: ${e.message}")
            false
        }
    }
}
