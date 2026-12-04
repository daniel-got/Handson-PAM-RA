package com.example.laporkampus

import com.example.laporkampus.ai.AsistenLaporan
import com.example.laporkampus.ai.AsistenPalsu
import com.example.laporkampus.data.DrafFormulir
import com.example.laporkampus.data.PengaturanAplikasi
import com.example.laporkampus.data.PengaturanSumber
import com.example.laporkampus.data.PenyimpanDraf
import com.example.laporkampus.data.Sumber
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.StatusLaporan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import org.koin.dsl.module

class SumberUji(
    awal: List<Laporan> = listOf(
        Laporan(
            id = 1,
            judul = "Proyektor mati",
            lokasi = "GKU 1 R201",
            status = StatusLaporan.Baru,
            kategori = "Proyektor",
            urgensi = "Tinggi",
        ),
        Laporan(
            id = 2,
            judul = "AC bocor",
            lokasi = "GKU 2 R305",
            status = StatusLaporan.Diproses("Pak Agus"),
            kategori = "AC",
            urgensi = "Sedang",
        ),
    ),
    var gagal: Boolean = false,
) : Sumber<Laporan> {

    private val daftar = MutableStateFlow(awal)
    val terkirim = mutableListOf<Laporan>()

    override suspend fun semua(): List<Laporan> {
        if (gagal) throw IllegalStateException("Simulasi gagal semua()")
        return daftar.value
    }

    override suspend fun ambil(id: Int): Laporan {
        if (gagal) throw IllegalStateException("Simulasi gagal ambil()")
        return daftar.value.find { it.id == id }
            ?: throw NoSuchElementException("Laporan #$id tidak ditemukan")
    }

    override fun pantau(id: Int): Flow<Laporan> =
        daftar.mapNotNull { list -> list.find { it.id == id } }

    override fun pantauSemua(): Flow<List<Laporan>> = daftar.asStateFlow()

    override suspend fun kirim(baru: Laporan): Laporan {
        if (gagal) throw IllegalStateException("Simulasi gagal kirim()")
        val idBaru = (daftar.value.maxOfOrNull { it.id } ?: 0) + 1
        val tersimpan = baru.copy(id = idBaru, status = StatusLaporan.Baru)
        terkirim += tersimpan
        daftar.update { it + tersimpan }
        return tersimpan
    }

    override suspend fun segarkan() {
        if (gagal) throw IllegalStateException("Simulasi gagal segarkan()")
    }
}

class DrafUji(
    var tersimpan: DrafFormulir? = null,
) : PenyimpanDraf {
    var jumlahSimpan = 0
    var jumlahHapus = 0

    override suspend fun muat(): DrafFormulir? = tersimpan

    override suspend fun simpan(draf: DrafFormulir) {
        jumlahSimpan += 1
        tersimpan = draf
    }

    override suspend fun hapus() {
        jumlahHapus += 1
        tersimpan = null
    }
}

class PengaturanUji : PengaturanSumber {
    private val aliran = MutableStateFlow(PengaturanAplikasi())
    override fun pantau(): Flow<PengaturanAplikasi> = aliran.asStateFlow()
    override suspend fun simpanNama(nama: String) {
        aliran.update { it.copy(namaPelapor = nama.trim().ifBlank { IdentitasPembuat.NAMA }) }
    }
    override suspend fun ubahTemaGelap(gelap: Boolean) {
        aliran.update { it.copy(temaGelap = gelap) }
    }
}

fun buatModulUji(
    sumber: SumberUji = SumberUji(),
    draf: DrafUji = DrafUji(),
    asisten: AsistenLaporan = AsistenPalsu(),
    pengaturan: PengaturanSumber = PengaturanUji(),
) = module {
    single<Sumber<Laporan>> { sumber }
    single<PenyimpanDraf> { draf }
    single<AsistenLaporan> { asisten }
    single<PengaturanSumber> { pengaturan }
}

val modulUji = buatModulUji()
