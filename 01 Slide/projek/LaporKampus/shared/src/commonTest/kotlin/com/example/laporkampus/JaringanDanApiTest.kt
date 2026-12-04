package com.example.laporkampus

import com.example.laporkampus.data.LaporanApi
import com.example.laporkampus.data.LaporanBaruDto
import com.example.laporkampus.data.LaporanDto
import com.example.laporkampus.data.SumberLaporanJaringan
import com.example.laporkampus.data.buatClient
import com.example.laporkampus.data.keLaporan
import com.example.laporkampus.data.pesanUntuk
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.StatusLaporan
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class JaringanDanApiTest {

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())

    @Test
    fun laporanApiMemanggilEndpointDanMengabaikanKunciAsing() = runTest {
        var pathDipanggil = ""
        val engine = MockEngine { request ->
            pathDipanggil = "${request.method.value} ${request.url.encodedPathAndQuery}"
            respond(
                content = """
                    [
                      {"id": 1, "userId": 1, "title": "lorem", "body": "ipsum", "kunciAsing": "abaikan"},
                      {"id": 2, "userId": 1, "title": "dolor", "body": "sit", "ekstra": 99}
                    ]
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = jsonHeaders,
            )
        }
        val api = LaporanApi(buatClient(engine))

        val hasil = api.semua()

        assertEquals("GET /posts?_limit=12", pathDipanggil)
        assertEquals(2, hasil.size)
        assertEquals(1, hasil[0].id)
        assertEquals(2, hasil[1].id)
    }

    @Test
    fun laporanApiAmbilDanKirimMemanggilEndpointYangTepat() = runTest {
        val panggilan = mutableListOf<String>()
        val engine = MockEngine { request ->
            panggilan += "${request.method.value} ${request.url.encodedPath}"
            when {
                request.method == HttpMethod.Get && request.url.encodedPath == "/posts/7" ->
                    respond(
                        content = """{"id": 7, "userId": 1, "title": "judul", "body": "isi"}""",
                        status = HttpStatusCode.OK,
                        headers = jsonHeaders,
                    )

                request.method == HttpMethod.Post && request.url.encodedPath == "/posts" ->
                    respond(
                        content = """{"id": 101, "userId": 1, "title": "AC bocor", "body": "GKU 1"}""",
                        status = HttpStatusCode.Created,
                        headers = jsonHeaders,
                    )

                else -> respond("Not found", HttpStatusCode.NotFound)
            }
        }
        val api = LaporanApi(buatClient(engine))

        val satu = api.ambil(7)
        val terkirim = api.kirim(LaporanBaruDto(title = "AC bocor", body = "GKU 1"))

        assertEquals(listOf("GET /posts/7", "POST /posts"), panggilan)
        assertEquals(7, satu.id)
        assertEquals(101, terkirim.id)
    }

    @Test
    fun laporanDtoKeLaporanMemetakanDeterministikKeModelItera() {
        val dto1 = LaporanDto(id = 1, title = "sunt aut", body = "quia et")
        val dto2 = LaporanDto(id = 2, title = "qui est", body = "est rerum")
        val dto3 = LaporanDto(id = 3, title = "ea molestias", body = "et iusto")

        val laporan1 = dto1.keLaporan()
        val laporan2 = dto2.keLaporan()
        val laporan3 = dto3.keLaporan()

        assertEquals(dto1.keLaporan(), laporan1)
        assertEquals(1, laporan1.id)
        assertTrue(laporan1.judul.isNotBlank())
        assertTrue(laporan1.lokasi.isNotBlank())
        val statusSet = setOf(
            laporan1.status::class,
            laporan2.status::class,
            laporan3.status::class,
        )
        assertEquals(
            setOf(StatusLaporan.Baru::class, StatusLaporan.Diproses::class, StatusLaporan.Selesai::class),
            statusSet,
        )
    }

    @Test
    fun pesanUntukMemetakanBerbagaiErrorJaringanKeBahasaIndonesia() = runTest {
        val engineError = MockEngine { request ->
            when (request.url.encodedPath) {
                "/posts/404" -> respond("Not found", HttpStatusCode.NotFound)
                "/posts/400" -> respond("Bad request", HttpStatusCode.BadRequest)
                "/posts/500" -> respond("Server error", HttpStatusCode.InternalServerError)
                else -> error("No network")
            }
        }
        val client = buatClient(engineError)
        val api = LaporanApi(client)

        val ex404 = assertFailsWith<ClientRequestException> { api.ambil(404) }
        val ex400 = assertFailsWith<ClientRequestException> { api.ambil(400) }
        val ex500 = assertFailsWith<ServerResponseException> { api.ambil(500) }
        val timeout = HttpRequestTimeoutException("https://jsonplaceholder.typicode.com/posts", 10_000L)

        assertEquals("Laporan tidak ditemukan.", pesanUntuk(ex404))
        assertEquals("Permintaan ditolak server.", pesanUntuk(ex400))
        assertEquals("Server sedang bermasalah. Coba lagi nanti.", pesanUntuk(ex500))
        assertEquals("Server terlalu lama menjawab. Coba lagi.", pesanUntuk(timeout))
        assertEquals("Tidak bisa terhubung. Periksa internet.", pesanUntuk(IllegalStateException("offline")))
    }

    @Test
    fun sumberLaporanJaringanMenyimpanHasilPostDanMemancarkanKePantauSemua() = runTest {
        val engine = MockEngine { request ->
            when (request.method) {
                HttpMethod.Get -> respond(
                    content = """[{"id": 1, "userId": 1, "title": "x", "body": "y"}]""",
                    status = HttpStatusCode.OK,
                    headers = jsonHeaders,
                )

                HttpMethod.Post -> respond(
                    content = """{"id": 101, "userId": 1, "title": "Proyektor mati", "body": "GKU 2 R301"}""",
                    status = HttpStatusCode.Created,
                    headers = jsonHeaders,
                )

                else -> respond("Bad", HttpStatusCode.BadRequest)
            }
        }
        val sumber = SumberLaporanJaringan(LaporanApi(buatClient(engine)))

        val awal = sumber.semua()
        assertEquals(1, awal.size)

        val baru = sumber.kirim(
            Laporan(
                id = 0,
                judul = "Proyektor mati",
                lokasi = "GKU 2 R301",
                kategori = "Proyektor",
                urgensi = "Tinggi",
                deskripsi = "Tidak menyala",
            ),
        )

        assertEquals(101, baru.id)
        assertEquals("Proyektor mati", baru.judul)
        assertEquals("GKU 2 R301", baru.lokasi)
        val semuaTerbaru = sumber.pantauSemua().first()
        assertEquals(2, semuaTerbaru.size)
        assertTrue(semuaTerbaru.any { it.id == 101 && it.judul == "Proyektor mati" })
    }
}
