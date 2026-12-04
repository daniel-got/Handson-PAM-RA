package com.example.laporkampus.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.example.laporkampus.db.LaporKampusDb
import com.example.laporkampus.db.LaporanEntity
import com.example.laporkampus.logKampus
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.StatusLaporan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

fun LaporanEntity.keLaporan(): Laporan = Laporan(
    id = id.toInt(),
    judul = judul,
    lokasi = lokasi,
    fotoUrl = fotoUrl,
    status = when (status) {
        "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
        "Selesai" -> StatusLaporan.Selesai(catatan.orEmpty())
        "Ditolak" -> StatusLaporan.Ditolak(catatan.orEmpty())
        else -> StatusLaporan.Baru
    },
    kategori = kategori,
    urgensi = urgensi,
    deskripsi = deskripsi,
)

class SumberLaporanOffline(
    private val db: LaporKampusDb,
    private val api: LaporanApi,
) : Sumber<Laporan> {

    private val queries = db.laporanQueries

    override suspend fun semua(): List<Laporan> = withContext(Dispatchers.Default) {
        queries.semua().executeAsList().map { it.keLaporan() }
    }

    override suspend fun ambil(id: Int): Laporan = withContext(Dispatchers.Default) {
        queries.byId(id.toLong()).executeAsOneOrNull()?.keLaporan()
            ?: throw NoSuchElementException("Laporan #$id tidak ditemukan")
    }

    override fun pantau(id: Int): Flow<Laporan> =
        queries.byId(id.toLong())
            .asFlow()
            .mapToOneOrNull(Dispatchers.Default)
            .filterNotNull()
            .map { it.keLaporan() }

    override fun pantauSemua(): Flow<List<Laporan>> =
        queries.semua()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { daftar -> daftar.map { it.keLaporan() } }

    override suspend fun kirim(baru: Laporan): Laporan {
        val respons = api.kirim(baru.keLaporanBaruDto())
        return withContext(Dispatchers.Default) {
            val maxId = queries.semua().executeAsList().maxOfOrNull { it.id.toInt() } ?: 0
            val idUnik = maxOf(respons.id, maxId + 1)
            val tersimpan = baru.copy(id = idUnik, status = StatusLaporan.Baru)
            simpanKeDb(tersimpan, isLokal = 1L)
            logKampus("Penyimpanan", "Laporan lokal #${tersimpan.id} tersimpan ke SQLDelight")
            tersimpan
        }
    }

    override suspend fun segarkan() {
        val dariServer = api.semua().map { it.keLaporan() }
        withContext(Dispatchers.Default) {
            db.transaction {
                queries.hapusNonLokal()
                dariServer.forEach { laporan ->
                    val existing = queries.byId(laporan.id.toLong()).executeAsOneOrNull()
                    if (existing == null || existing.isLokal == 0L) {
                        simpanKeDb(laporan, isLokal = 0L)
                    }
                }
            }
            logKampus("Penyimpanan", "Sinkronisasi ${dariServer.size} laporan ke SQLDelight selesai")
        }
    }

    private fun simpanKeDb(laporan: Laporan, isLokal: Long) {
        val (statusTeks, petugas, catatan) = when (val st = laporan.status) {
            StatusLaporan.Baru -> Triple("Baru", null, null)
            is StatusLaporan.Diproses -> Triple("Diproses", st.petugas, null)
            is StatusLaporan.Selesai -> Triple("Selesai", null, st.catatan)
            is StatusLaporan.Ditolak -> Triple("Ditolak", null, st.alasan)
        }
        queries.simpan(
            id = laporan.id.toLong(),
            judul = laporan.judul,
            lokasi = laporan.lokasi,
            kategori = laporan.kategori,
            urgensi = laporan.urgensi,
            deskripsi = laporan.deskripsi,
            fotoUrl = laporan.fotoUrl,
            status = statusTeks,
            petugas = petugas,
            catatan = catatan,
            isLokal = isLokal,
        )
    }
}

