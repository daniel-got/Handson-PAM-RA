package com.example.laporkampus.ui.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.IdentitasPembuat
import com.example.laporkampus.data.PengaturanSumber
import com.example.laporkampus.logKampus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilUiState(
    val namaInput: String = IdentitasPembuat.NAMA,
    val temaGelap: Boolean = false,
    val pesan: String? = null,
)

class ProfilViewModel(
    private val pengaturanSumber: PengaturanSumber,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()
    private var sudahEditNama = false

    init {
        viewModelScope.launch {
            pengaturanSumber.pantau().collect { pengaturan ->
                _uiState.update { saatIni ->
                    saatIni.copy(
                        namaInput = if (sudahEditNama) saatIni.namaInput else pengaturan.namaPelapor,
                        temaGelap = pengaturan.temaGelap,
                    )
                }
            }
        }
    }

    fun ubahNamaInput(nama: String) {
        sudahEditNama = true
        _uiState.update { it.copy(namaInput = nama, pesan = null) }
    }

    fun simpanNama() {
        val nama = _uiState.value.namaInput.trim().ifBlank { IdentitasPembuat.NAMA }
        sudahEditNama = false
        viewModelScope.launch {
            pengaturanSumber.simpanNama(nama)
            logKampus("ProfilViewModel", "Nama pelapor diperbarui")
            _uiState.update { it.copy(namaInput = nama, pesan = "Nama pelapor tersimpan") }
        }
    }

    fun ubahTemaGelap(gelap: Boolean) {
        viewModelScope.launch {
            pengaturanSumber.ubahTemaGelap(gelap)
            logKampus("ProfilViewModel", "Tema gelap diubah ke $gelap")
        }
    }
}

