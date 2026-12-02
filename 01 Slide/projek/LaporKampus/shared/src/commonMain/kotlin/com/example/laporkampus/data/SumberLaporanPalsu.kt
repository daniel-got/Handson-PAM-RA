package com.example.laporkampus.data

import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.StatusLaporan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

class SumberLaporanPalsu : Sumber<Laporan> {
    private val daftar = MutableStateFlow(contohAwal())

    override suspend fun semua(): List<Laporan> = daftar.value

    override suspend fun ambil(id: Int): Laporan =
        daftar.value.find { it.id == id }
            ?: throw NoSuchElementException("Laporan #$id tidak ditemukan")

    override fun pantau(id: Int): Flow<Laporan> = flow {
        val dasar = ambil(id)
        emit(dasar.copy(status = StatusLaporan.Baru))
        delay(800)
        emit(dasar.copy(status = StatusLaporan.Diproses("Teknisi Kampus")))
        delay(800)
        emit(dasar.copy(status = StatusLaporan.Selesai("Perbaikan selesai")))
    }

    override fun pantauSemua(): Flow<List<Laporan>> = daftar.asStateFlow()

    override suspend fun kirim(baru: Laporan): Laporan {
        val idBaru = if (baru.id > 0) baru.id else (daftar.value.maxOfOrNull { it.id } ?: 0) + 1
        val tersimpan = baru.copy(id = idBaru)
        daftar.update { it + tersimpan }
        return tersimpan
    }

    override suspend fun segarkan() {
        // Data in-memory selalu mutakhir.
    }

    fun pantauStatus(id: Int, jedaMs: Long = 800L): Flow<StatusLaporan> = flow {
        emit(StatusLaporan.Baru)
        delay(jedaMs)
        emit(StatusLaporan.Diproses("Teknisi Kampus"))
        delay(jedaMs)
        emit(StatusLaporan.Selesai("Perbaikan selesai untuk laporan #$id"))
    }
}

private fun contohAwal(): List<Laporan> = listOf(
    Laporan(
        id = 1,
        judul = "Proyektor mati total",
        lokasi = "GKU 1 R201",
        status = StatusLaporan.Baru,
        kategori = "Proyektor",
        urgensi = "Tinggi",
        deskripsi = "Lampu indikator proyektor berkedip merah saat dinyalakan.",
    ),
    Laporan(
        id = 2,
        judul = "AC meneteskan air",
        lokasi = "GKU 2 R305",
        status = StatusLaporan.Diproses("Pak Agus"),
        kategori = "AC",
        urgensi = "Sedang",
        deskripsi = "Air menetes tepat di atas meja baris depan.",
    ),
    Laporan(
        id = 3,
        judul = "Keran air bocor terus",
        lokasi = "Perpustakaan Lt 1",
        status = StatusLaporan.Selesai("Seal keran diganti baru"),
        kategori = "Air & Sanitasi",
        urgensi = "Rendah",
    ),
    Laporan(
        id = 4,
        judul = "Lampu kelas padam 3 titik",
        lokasi = "Labtek 1 R104",
        status = StatusLaporan.Baru,
        kategori = "Listrik",
        urgensi = "Sedang",
    ),
    Laporan(
        id = 5,
        judul = "Stopkontak longgar dan percik",
        lokasi = "Labtek 2 R208",
        status = StatusLaporan.Diproses("Pak Hendra"),
        kategori = "Listrik",
        urgensi = "Tinggi",
    ),
    Laporan(
        id = 6,
        judul = "Wi-Fi kampus sering putus",
        lokasi = "Gedung C Lt 2",
        status = StatusLaporan.Baru,
        kategori = "Jaringan",
        urgensi = "Sedang",
    ),
    Laporan(
        id = 7,
        judul = "Engsel pintu kelas lepas",
        lokasi = "GKU 1 R108",
        status = StatusLaporan.Selesai("Engsel dikencangkan ulang"),
        kategori = "Bangunan",
        urgensi = "Rendah",
    ),
    Laporan(
        id = 8,
        judul = "AC tidak dingin sama sekali",
        lokasi = "Labtek 3 R302",
        status = StatusLaporan.Baru,
        kategori = "AC",
        urgensi = "Sedang",
    ),
    Laporan(
        id = 9,
        judul = "Kabel HDMI podium rusak",
        lokasi = "GKU 2 Aula",
        status = StatusLaporan.Diproses("Mas Rizky"),
        kategori = "Proyektor",
        urgensi = "Tinggi",
    ),
    Laporan(
        id = 10,
        judul = "Kaca jendela retak",
        lokasi = "Gedung D R102",
        status = StatusLaporan.Baru,
        kategori = "Bangunan",
        urgensi = "Tinggi",
    ),
)
