package com.example.laporkampus.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.DrafFormulir
import com.example.laporkampus.data.PenyimpanDraf
import com.example.laporkampus.data.PenyimpananLaporan
import com.example.laporkampus.data.Sumber
import com.example.laporkampus.data.pesanUntuk
import com.example.laporkampus.logKampus
import com.example.laporkampus.model.KATEGORI
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.URGENSI
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class FormLaporanViewModel(
    private val sumber: Sumber<Laporan> = PenyimpananLaporan,
    private val penyimpanDraf: PenyimpanDraf? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()
    private var sudahDiubahPelapor = false
    private var sudahTerapkanSaranAwal = false

    init {
        if (penyimpanDraf != null) {
            viewModelScope.launch {
                val draf = penyimpanDraf.muat()
                if (draf != null && !sudahDiubahPelapor) {
                    _uiState.update {
                        it.copy(
                            judul = draf.judul.take(BATAS_JUDUL),
                            lokasi = draf.lokasi,
                            kategori = draf.kategori,
                            urgensi = draf.urgensi,
                            deskripsi = draf.deskripsi,
                        )
                    }
                }
            }

            viewModelScope.launch {
                _uiState
                    .map {
                        DrafFormulir(
                            judul = it.judul,
                            lokasi = it.lokasi,
                            kategori = it.kategori,
                            urgensi = it.urgensi,
                            deskripsi = it.deskripsi,
                        )
                    }
                    .distinctUntilChanged()
                    .drop(1)
                    .debounce(500)
                    .collect { draf ->
                        if (draf == DrafFormulir()) {
                            penyimpanDraf.hapus()
                        } else {
                            penyimpanDraf.simpan(draf)
                        }
                    }
            }
        }
    }

    fun ubahJudul(nilai: String) = perbaruiInput {
        it.copy(judul = nilai.take(BATAS_JUDUL))
    }

    fun ubahLokasi(nilai: String) = perbaruiInput {
        it.copy(lokasi = nilai)
    }

    fun ubahKategori(nilai: String) = perbaruiInput {
        it.copy(kategori = nilai)
    }

    fun ubahUrgensi(nilai: String) = perbaruiInput {
        it.copy(urgensi = nilai)
    }

    fun ubahDeskripsi(nilai: String) = perbaruiInput {
        it.copy(deskripsi = nilai)
    }

    fun lampirkanFoto(data: ByteArray?) {
        if (data == null || data.isEmpty()) return
        _uiState.update { it.copy(fotoBytes = data, izinKameraDitolak = false, pesan = null) }
    }

    fun hapusFoto() {
        _uiState.update { it.copy(fotoBytes = null) }
    }

    fun tandaiIzinKameraDitolak() {
        _uiState.update { it.copy(izinKameraDitolak = true) }
    }

    fun terapkanSaranDariRute(
        kategori: String,
        lokasi: String,
        urgensi: String,
        deskripsi: String,
    ) {
        if (sudahTerapkanSaranAwal) return
        sudahTerapkanSaranAwal = true
        terapkanSaran(kategori = kategori, lokasi = lokasi, urgensi = urgensi, deskripsi = deskripsi)
    }

    fun terapkanSaran(
        kategori: String,
        lokasi: String,
        urgensi: String,
        deskripsi: String,
    ) {
        if (kategori.isBlank() && lokasi.isBlank() && urgensi.isBlank() && deskripsi.isBlank()) {
            return
        }
        perbaruiInput { state ->
            state.copy(
                lokasi = lokasi.trim().ifBlank { state.lokasi },
                kategori = kategori.trim().takeIf { it in KATEGORI } ?: state.kategori,
                urgensi = urgensi.trim().takeIf { it in URGENSI } ?: state.urgensi,
                deskripsi = deskripsi.trim().ifBlank { state.deskripsi },
            )
        }
    }

    private inline fun perbaruiInput(ubah: (FormLaporanUiState) -> FormLaporanUiState) {
        sudahDiubahPelapor = true
        _uiState.update { ubah(it).copy(pengirimanBerhasil = false, pesan = null) }
    }

    fun kosongkan() {
        sudahDiubahPelapor = true
        _uiState.value = FormLaporanUiState()
        if (penyimpanDraf != null) {
            viewModelScope.launch { penyimpanDraf.hapus() }
        }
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
                        fotoBytes = saatIni.fotoBytes,
                    ),
                )
                penyimpanDraf?.hapus()
                logKampus("FormViewModel", "Laporan #${tersimpan.id} berhasil dikirim")
                _uiState.value = FormLaporanUiState(
                    pengirimanBerhasil = true,
                    idLaporanBaru = tersimpan.id,
                    pesan = "Laporan terkirim",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val pesan = pesanUntuk(e)
                logKampus("FormViewModel", "Gagal kirim laporan: $pesan")
                _uiState.update {
                    it.copy(
                        sedangMengirim = false,
                        pengirimanBerhasil = false,
                        pesan = pesan,
                    )
                }
            }
        }
    }

    companion object {
        const val BATAS_JUDUL = 40
    }
}
