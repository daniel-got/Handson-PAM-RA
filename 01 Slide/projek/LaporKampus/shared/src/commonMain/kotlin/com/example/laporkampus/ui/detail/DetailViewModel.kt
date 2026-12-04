package com.example.laporkampus.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.PenyimpananLaporan
import com.example.laporkampus.data.Sumber
import com.example.laporkampus.logKampus
import com.example.laporkampus.model.Laporan
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed class DetailUiState {
    data object Memuat : DetailUiState()
    data class Ada(val laporan: Laporan) : DetailUiState()
    data object TidakDitemukan : DetailUiState()
}

class DetailViewModel(
    private val id: Int,
    sumber: Sumber<Laporan> = PenyimpananLaporan,
) : ViewModel() {

    val uiState: StateFlow<DetailUiState> = sumber.pantauSemua()
        .map { semua ->
            val laporan = semua.find { it.id == id }
            if (laporan == null) {
                logKampus("DetailViewModel", "Laporan #$id tidak ditemukan")
                DetailUiState.TidakDitemukan
            } else {
                DetailUiState.Ada(laporan)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState.Memuat,
        )
}

