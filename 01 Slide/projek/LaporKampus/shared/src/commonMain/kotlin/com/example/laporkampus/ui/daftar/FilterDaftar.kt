package com.example.laporkampus.ui.daftar

import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.StatusLaporan

enum class FilterStatus(val label: String) {
    SEMUA("Semua"),
    BARU("Baru"),
    DIPROSES("Diproses"),
    SELESAI("Selesai"),
}

fun saringDanUrutkan(daftar: List<Laporan>, filter: FilterStatus): List<Laporan> =
    daftar
        .filter { laporan ->
            when (filter) {
                FilterStatus.SEMUA -> true
                FilterStatus.BARU -> laporan.status is StatusLaporan.Baru
                FilterStatus.DIPROSES -> laporan.status is StatusLaporan.Diproses
                FilterStatus.SELESAI -> laporan.status is StatusLaporan.Selesai
            }
        }
        .sortedByDescending { it.id }

fun hitungLaporanAktif(daftar: List<Laporan>): Int =
    daftar.count { it.status is StatusLaporan.Baru || it.status is StatusLaporan.Diproses }
