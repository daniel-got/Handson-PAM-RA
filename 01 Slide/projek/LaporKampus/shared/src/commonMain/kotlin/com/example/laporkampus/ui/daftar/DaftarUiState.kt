package com.example.laporkampus.ui.daftar

import com.example.laporkampus.model.Laporan

sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data class Berhasil(
        val laporan: List<Laporan>,
        val pesanOffline: String? = null,
    ) : DaftarUiState

    data class Gagal(val pesan: String) : DaftarUiState
}
