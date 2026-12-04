package com.example.laporkampus.ui.daftar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.Sumber
import com.example.laporkampus.data.pesanUntuk
import com.example.laporkampus.logKampus
import com.example.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal sealed interface StatusSegarkan {
    data object Memuat : StatusSegarkan
    data object Selesai : StatusSegarkan
    data class Gagal(val pesan: String) : StatusSegarkan
}

class DaftarViewModel(
    private val sumber: Sumber<Laporan>,
) : ViewModel() {

    private val statusSegarkan = MutableStateFlow<StatusSegarkan>(StatusSegarkan.Memuat)
    private var muatJob: Job? = null

    val uiState: StateFlow<DaftarUiState> = combine(
        sumber.pantauSemua(),
        statusSegarkan,
    ) { daftar, status ->
        if (daftar.isNotEmpty()) {
            DaftarUiState.Berhasil(
                laporan = daftar,
                pesanOffline = if (status is StatusSegarkan.Gagal) PESAN_OFFLINE else null,
            )
        } else {
            when (status) {
                StatusSegarkan.Memuat -> DaftarUiState.Memuat
                StatusSegarkan.Selesai -> DaftarUiState.Berhasil(emptyList())
                is StatusSegarkan.Gagal -> DaftarUiState.Gagal(status.pesan)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = DaftarUiState.Memuat,
    )

    init {
        muat()
    }

    fun muat() {
        muatJob?.cancel()
        statusSegarkan.value = StatusSegarkan.Memuat
        muatJob = viewModelScope.launch {
            statusSegarkan.value = segarkanAman()
        }
    }

    internal suspend fun segarkanAman(): StatusSegarkan = try {
        sumber.segarkan()
        StatusSegarkan.Selesai
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val pesan = pesanUntuk(e)
        logKampus("DaftarViewModel", "Segarkan gagal: $pesan")
        StatusSegarkan.Gagal(pesan)
    }

    companion object {
        const val PESAN_OFFLINE = "Offline. Menampilkan data terakhir."
    }
}
