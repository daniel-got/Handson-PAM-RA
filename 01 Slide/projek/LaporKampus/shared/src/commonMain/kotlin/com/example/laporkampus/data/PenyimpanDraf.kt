package com.example.laporkampus.data

import com.example.laporkampus.db.DrafQueries
import com.example.laporkampus.logKampus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class DrafFormulir(
    val judul: String = "",
    val lokasi: String = "",
    val kategori: String = "Lainnya",
    val urgensi: String = "Sedang",
    val deskripsi: String = "",
)

interface PenyimpanDraf {
    suspend fun muat(): DrafFormulir?
    suspend fun simpan(draf: DrafFormulir)
    suspend fun hapus()
}

class PenyimpanDrafSqlDelight(
    private val queries: DrafQueries,
) : PenyimpanDraf {

    override suspend fun muat(): DrafFormulir? = withContext(Dispatchers.Default) {
        queries.ambilDraf().executeAsOneOrNull()?.let { entitas ->
            DrafFormulir(
                judul = entitas.judul,
                lokasi = entitas.lokasi,
                kategori = entitas.kategori,
                urgensi = entitas.urgensi,
                deskripsi = entitas.deskripsi,
            )
        }
    }

    override suspend fun simpan(draf: DrafFormulir) {
        withContext(Dispatchers.Default) {
            queries.simpanDraf(
                judul = draf.judul,
                lokasi = draf.lokasi,
                kategori = draf.kategori,
                urgensi = draf.urgensi,
                deskripsi = draf.deskripsi,
            )
            logKampus("Draf", "Draf formulir tersimpan lokal")
        }
    }

    override suspend fun hapus() {
        withContext(Dispatchers.Default) {
            queries.hapusDraf()
            logKampus("Draf", "Draf formulir dihapus")
        }
    }
}

