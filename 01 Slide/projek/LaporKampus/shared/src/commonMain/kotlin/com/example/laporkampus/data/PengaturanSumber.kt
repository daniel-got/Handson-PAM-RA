package com.example.laporkampus.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.example.laporkampus.IdentitasPembuat
import com.example.laporkampus.db.Pengaturan
import com.example.laporkampus.db.PengaturanQueries
import com.example.laporkampus.logKampus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class PengaturanAplikasi(
    val namaPelapor: String = IdentitasPembuat.NAMA,
    val temaGelap: Boolean = false,
)

interface PengaturanSumber {
    fun pantau(): Flow<PengaturanAplikasi>
    suspend fun simpanNama(nama: String)
    suspend fun ubahTemaGelap(gelap: Boolean)
}

class PengaturanSqlDelight(
    private val queries: PengaturanQueries,
) : PengaturanSumber {

    override fun pantau(): Flow<PengaturanAplikasi> =
        queries.ambilPengaturan()
            .asFlow()
            .mapToOneOrNull(Dispatchers.Default)
            .map { entitas ->
                if (entitas == null) {
                    PengaturanAplikasi()
                } else {
                    PengaturanAplikasi(
                        namaPelapor = entitas.namaPelapor,
                        temaGelap = entitas.temaGelap != 0L,
                    )
                }
            }

    override suspend fun simpanNama(nama: String) {
        perbaruiPengaturan { saatIni ->
            nama.trim().ifBlank { IdentitasPembuat.NAMA } to (saatIni?.temaGelap ?: 0L)
        }
    }

    override suspend fun ubahTemaGelap(gelap: Boolean) {
        perbaruiPengaturan { saatIni ->
            (saatIni?.namaPelapor ?: IdentitasPembuat.NAMA) to if (gelap) 1L else 0L
        }
    }

    private suspend fun perbaruiPengaturan(
        ubah: (Pengaturan?) -> Pair<String, Long>,
    ) {
        withContext(Dispatchers.Default) {
            val saatIni = queries.ambilPengaturan().executeAsOneOrNull()
            val (namaPelapor, temaGelap) = ubah(saatIni)
            queries.simpanPengaturan(namaPelapor = namaPelapor, temaGelap = temaGelap)
            logKampus("Pengaturan", "Pengaturan tersimpan (temaGelap=${temaGelap != 0L})")
        }
    }
}
