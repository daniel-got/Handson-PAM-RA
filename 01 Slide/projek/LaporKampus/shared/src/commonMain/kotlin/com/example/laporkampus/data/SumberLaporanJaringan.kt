package com.example.laporkampus.data

import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.StatusLaporan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

class SumberLaporanJaringan(
    private val api: LaporanApi,
) : Sumber<Laporan> {

    private val daftar = MutableStateFlow<List<Laporan>>(emptyList())
    private val laporanLokal = mutableListOf<Laporan>()

    override suspend fun semua(): List<Laporan> {
        val hasilServer = api.semua().map { it.keLaporan() }
        val gabungan = hasilServer + laporanLokal
        daftar.value = gabungan
        return gabungan
    }

    override suspend fun ambil(id: Int): Laporan =
        daftar.value.find { it.id == id } ?: api.ambil(id).keLaporan()

    override fun pantau(id: Int): Flow<Laporan> = flow {
        emit(ambil(id))
    }

    override fun pantauSemua(): Flow<List<Laporan>> = daftar.asStateFlow()

    override suspend fun kirim(baru: Laporan): Laporan {
        val isiBody = buildString {
            append("Lokasi: ${baru.lokasi}")
            append("\nKategori: ${baru.kategori}")
            append("\nUrgensi: ${baru.urgensi}")
            if (baru.deskripsi.isNotBlank()) {
                append("\n${baru.deskripsi}")
            }
        }
        val respons = api.kirim(LaporanBaruDto(title = baru.judul, body = isiBody))
        val idUnik = maxOf(
            respons.id,
            ((daftar.value.maxOfOrNull { it.id } ?: 0) + 1),
        )
        val tersimpan = baru.copy(id = idUnik, status = StatusLaporan.Baru)
        laporanLokal += tersimpan
        daftar.update { it + tersimpan }
        return tersimpan
    }

    override suspend fun segarkan() {
        semua()
    }
}

