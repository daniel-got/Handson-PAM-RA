package com.example.laporkampus.ui.daftar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.Sumber
import com.example.laporkampus.data.pesanUntuk
import com.example.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DaftarViewModel(
    private val sumber: Sumber<Laporan>,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DaftarUiState>(DaftarUiState.Memuat)
    val uiState: StateFlow<DaftarUiState> = _uiState.asStateFlow()
    private var muatJob: Job? = null

    init {
        muat()
        viewModelScope.launch {
            sumber.pantauSemua().collect { terbaru ->
                if (_uiState.value is DaftarUiState.Berhasil && terbaru.isNotEmpty()) {
                    _uiState.value = DaftarUiState.Berhasil(terbaru)
                }
            }
        }
    }

    fun muat() {
        muatJob?.cancel()
        _uiState.value = DaftarUiState.Memuat
        muatJob = viewModelScope.launch {
            _uiState.value = ambilDataAman()
        }
    }

    internal suspend fun ambilDataAman(): DaftarUiState = try {
        DaftarUiState.Berhasil(sumber.semua())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        DaftarUiState.Gagal(pesanUntuk(e))
    }
}
