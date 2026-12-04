package com.example.laporkampus.ui.asisten

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.ai.AsistenLaporan
import com.example.laporkampus.ai.AsistenPalsu
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AsistenViewModel(
    private val asisten: AsistenLaporan = AsistenPalsu(),
) : ViewModel() {

    val modeDemo: Boolean = asisten.modeDemo

    private val _deskripsi = MutableStateFlow("")
    val deskripsi: StateFlow<String> = _deskripsi.asStateFlow()

    private val _uiState = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val uiState: StateFlow<AsistenUiState> = _uiState.asStateFlow()

    fun ubahDeskripsi(nilai: String) {
        _deskripsi.value = nilai
        if (_uiState.value is AsistenUiState.Gagal) {
            _uiState.value = AsistenUiState.Kosong
        }
    }

    fun mintaSaran(isi: String = _deskripsi.value) {
        if (_uiState.value is AsistenUiState.Memuat) return
        val masukan = isi.trim()
        if (masukan.isEmpty()) {
            _uiState.value = AsistenUiState.Gagal("Tuliskan deskripsi masalah terlebih dahulu.")
            return
        }

        _uiState.value = AsistenUiState.Memuat
        viewModelScope.launch {
            try {
                asisten.sarankan(masukan).fold(
                    onSuccess = { saran ->
                        _uiState.value = AsistenUiState.Saran(saran)
                    },
                    onFailure = { err ->
                        _uiState.value = AsistenUiState.Gagal(
                            err.message ?: "Gagal meminta saran AI. Coba lagi.",
                        )
                    },
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun abaikan() {
        _uiState.value = AsistenUiState.Kosong
    }
}
