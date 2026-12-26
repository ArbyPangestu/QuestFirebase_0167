package com.example.praktikum14.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.praktikum14.modeldata.DetailSiswa
import com.example.praktikum14.modeldata.UIStateSiswa
import com.example.praktikum14.modeldata.toDataSiswa
import com.example.praktikum14.modeldata.toUiStateSiswa
import com.example.praktikum14.repositori.RepositorySiswa
import com.example.praktikum14.view.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    private val idSiswa: Long = savedStateHandle.get<String>(DestinasiEdit.itemIdArg)?.toLong()
        ?: error("idSiswa tidak ditemukan di SavedStateHandle")

    init {
        viewModelScope.launch {
            try {
                repositorySiswa.getSatuSiswa(idSiswa)?.let {
                    uiStateSiswa = it.toUiStateSiswa(isEntryValid = true)
                }
            } catch (e: Exception) {
                // data gagal dimuat, form tetap kosong
            }
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa =
            UIStateSiswa(detailSiswa = detailSiswa, isEntryValid = validasiInput(detailSiswa))
    }

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    suspend fun editSatuSiswa(): Boolean {
        if (!validasiInput(uiStateSiswa.detailSiswa)) return false
        return try {
            repositorySiswa.editSatuSiswa(
                idSiswa,
                uiStateSiswa.detailSiswa.toDataSiswa().copy(id = idSiswa)
            )
            println("Update Sukses: $idSiswa")
            true
        } catch (e: Exception) {
            println("Update Error: ${e.message}")
            false
        }
    }
}
