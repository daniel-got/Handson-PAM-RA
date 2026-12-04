package com.example.laporkampus.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.PenyimpananLaporan
import com.example.laporkampus.data.Sumber
import com.example.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormLaporanViewModel(
    private val sumber: Sumber<Laporan> = PenyimpananLaporan,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()

    fun ubahJudul(nilai: String) {
        _uiState.update { it.copy(judul = nilai.take(BATAS_JUDUL), pengirimanBerhasil = false, pesan = null) }
    }

    fun ubahLokasi(nilai: String) {
        _uiState.update { it.copy(lokasi = nilai, pengirimanBerhasil = false, pesan = null) }
    }

    fun ubahKategori(nilai: String) {
        _uiState.update { it.copy(kategori = nilai, pengirimanBerhasil = false, pesan = null) }
    }

    fun ubahUrgensi(nilai: String) {
        _uiState.update { it.copy(urgensi = nilai, pengirimanBerhasil = false, pesan = null) }
    }

    fun ubahDeskripsi(nilai: String) {
        _uiState.update { it.copy(deskripsi = nilai, pengirimanBerhasil = false, pesan = null) }
    }

    fun kosongkan() {
        _uiState.value = FormLaporanUiState()
    }

    fun bersihkanPesan() {
        _uiState.update { it.copy(pengirimanBerhasil = false, idLaporanBaru = null, pesan = null) }
    }

    fun kirim() {
        val saatIni = _uiState.value
        if (!saatIni.bisaKirim) return

        _uiState.update {
            it.copy(sedangMengirim = true, pengirimanBerhasil = false, idLaporanBaru = null, pesan = null)
        }
        viewModelScope.launch {
            try {
                val tersimpan = sumber.kirim(
                    Laporan(
                        id = 0,
                        judul = saatIni.judul.trim(),
                        lokasi = saatIni.lokasi.trim(),
                        kategori = saatIni.kategori.trim().ifBlank { "Lainnya" },
                        urgensi = saatIni.urgensi.trim().ifBlank { "Sedang" },
                        deskripsi = saatIni.deskripsi.trim(),
                    ),
                )
                _uiState.value = FormLaporanUiState(
                    pengirimanBerhasil = true,
                    idLaporanBaru = tersimpan.id,
                    pesan = "Laporan terkirim",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMengirim = false,
                        pengirimanBerhasil = false,
                        pesan = e.message?.takeIf(String::isNotBlank) ?: "Gagal mengirim laporan",
                    )
                }
            }
        }
    }

    companion object {
        const val BATAS_JUDUL = 40
    }
}
