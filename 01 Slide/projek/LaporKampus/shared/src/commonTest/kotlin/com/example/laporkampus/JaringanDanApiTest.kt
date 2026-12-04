package com.example.laporkampus

import com.example.laporkampus.data.LaporanApi
import com.example.laporkampus.data.LaporanBaruDto
import com.example.laporkampus.data.buatClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
