package com.example.laporkampus.data

import com.example.laporkampus.model.Laporan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

suspend fun ambilLaporan(id: Int): Laporan {
    delay(1000)
    return Laporan(id = id, judul = "Proyektor mati", lokasi = "GKU 1 R201", fotoUrl = null)
}

suspend fun ambilRiwayat(id: Int): List<String> {
    delay(1500)
    return listOf("Dikirim 08.10", "Diterima 08.40")
}

suspend fun muatDetail(id: Int): Laporan =
    withContext(Dispatchers.IO) {
        ambilLaporan(id)
    }
