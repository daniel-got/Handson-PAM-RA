package com.example.laporkampus

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.laporkampus.db.LaporKampusDb
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class OfflineStorageTest {

    private lateinit var driver: JdbcSqliteDriver
    private lateinit var db: LaporKampusDb

    @BeforeTest
    fun setup() {
        driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        LaporKampusDb.Schema.create(driver)
        db = LaporKampusDb(driver)
    }

    @AfterTest
    fun teardown() {
        driver.close()
    }

    @Test
    fun simpanDuaKaliLaluExecuteAsListMengembalikanUrutanTerbaruDiAtas() {
        val queries = db.laporanQueries
        queries.simpan(
            id = 7L,
            judul = "AC mati",
            lokasi = "GKU 1 R201",
            kategori = "AC",
            urgensi = "Tinggi",
            deskripsi = "Tidak dingin",
            fotoUrl = null,
            status = "Diproses",
            petugas = "Pak Joko",
            catatan = null,
            isLokal = 0L,
        )
        queries.simpan(
            id = 8L,
            judul = "Kursi patah",
            lokasi = "GKU 2 R305",
            kategori = "Bangunan",
            urgensi = "Sedang",
            deskripsi = "Kaki kursi lepas",
            fotoUrl = null,
            status = "Baru",
            petugas = null,
            catatan = null,
            isLokal = 0L,
        )

        val semua = queries.semua().executeAsList()
        println("Hasil executeAsList: $semua")

        assertEquals(2, semua.size)
        assertEquals(8L, semua[0].id)
        assertEquals("Kursi patah", semua[0].judul)
        assertEquals(7L, semua[1].id)
        assertEquals("Pak Joko", semua[1].petugas)
        assertNotNull(queries.byId(7L).executeAsOneOrNull())
    }
}
