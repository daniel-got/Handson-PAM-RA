package com.example.laporkampus

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.laporkampus.data.DrafFormulir
import com.example.laporkampus.data.LaporanApi
import com.example.laporkampus.data.PengaturanAplikasi
import com.example.laporkampus.data.PengaturanSqlDelight
import com.example.laporkampus.data.PenyimpanDrafSqlDelight
import com.example.laporkampus.data.SumberLaporanOffline
import com.example.laporkampus.data.buatClient
import com.example.laporkampus.db.LaporKampusDb
import com.example.laporkampus.model.Laporan
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OfflineStorageTest {

    private lateinit var driver: JdbcSqliteDriver
    private lateinit var db: LaporKampusDb
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())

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
    fun sumberOfflineMenyimpanCacheLokalMempertahankanSaatGagalDanMenjagaLaporanLokal() = runTest {
        var offline = false
        val engine = MockEngine { request ->
            if (offline) error("Tidak ada internet")
            when (request.method) {
                HttpMethod.Get -> respond(
                    content = """
                        [
                          {"id": 1, "userId": 1, "title": "a", "body": "b"},
                          {"id": 2, "userId": 1, "title": "c", "body": "d"}
                        ]
                    """.trimIndent(),
                    status = HttpStatusCode.OK,
                    headers = jsonHeaders,
                )

                HttpMethod.Post -> respond(
                    content = """{"id": 101, "userId": 1, "title": "Kabel putus", "body": "GKU 1"}""",
                    status = HttpStatusCode.Created,
                    headers = jsonHeaders,
                )

                else -> respond("Bad", HttpStatusCode.BadRequest)
            }
        }
        val sumber = SumberLaporanOffline(db, LaporanApi(buatClient(engine)))

        sumber.segarkan()
        assertEquals(2, sumber.semua().size)

        val lokal = sumber.kirim(
            Laporan(id = 0, judul = "Kabel putus", lokasi = "GKU 1 R102"),
        )
        assertEquals(101, lokal.id)
        assertEquals(3, sumber.pantauSemua().first().size)

        // Saat segarkan gagal (offline), cache dan laporan lokal tetap utuh.
        offline = true
        assertFailsWith<IllegalStateException> {
            sumber.segarkan()
        }
        val saatOffline = sumber.pantauSemua().first()
        assertEquals(3, saatOffline.size)
        assertTrue(saatOffline.any { it.id == 101 && it.judul == "Kabel putus" })

        // Saat online kembali dan segarkan ulang, laporan lokal tetap terjaga walau server hanya mengembalikan id 1 & 2.
        offline = false
        sumber.segarkan()
        val setelahSegarkan = sumber.pantauSemua().first()
        assertEquals(3, setelahSegarkan.size)
        assertTrue(setelahSegarkan.any { it.id == 101 && it.judul == "Kabel putus" })
    }

    @Test
    fun penyimpanDrafMenyimpanMemuatDanMenghapusDraf() = runTest {
        val penyimpan = PenyimpanDrafSqlDelight(db.drafQueries)

        assertNull(penyimpan.muat())

        val draf = DrafFormulir(
            judul = "Pintu macet",
            lokasi = "GKU 2 R305",
            kategori = "Bangunan",
            urgensi = "Sedang",
            deskripsi = "Susah dibuka",
        )
        penyimpan.simpan(draf)
        assertEquals(draf, penyimpan.muat())

        penyimpan.hapus()
        assertNull(penyimpan.muat())
    }

    @Test
    fun pengaturanMenyimpanNamaPelaporDanTemaGelapSecaraPermanen() = runTest {
        val pengaturanAwal = PengaturanSqlDelight(db.pengaturanQueries)

        assertEquals(
            PengaturanAplikasi(namaPelapor = IdentitasPembuat.NAMA, temaGelap = false),
            pengaturanAwal.pantau().first(),
        )

        pengaturanAwal.simpanNama("Rina Putri")
        pengaturanAwal.ubahTemaGelap(true)

        val pengaturanBaru = PengaturanSqlDelight(db.pengaturanQueries)
        assertEquals(
            PengaturanAplikasi(namaPelapor = "Rina Putri", temaGelap = true),
            pengaturanBaru.pantau().first(),
        )
    }
}
