package com.example.laporkampus.data

import com.example.laporkampus.logKampus
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

const val BASE_URL = "https://jsonplaceholder.typicode.com"

class LaporanApi(private val client: HttpClient) {
    suspend fun semua(): List<LaporanDto> {
        logKampus("Jaringan", "GET $BASE_URL/posts?_limit=12")
        return client.get("$BASE_URL/posts?_limit=12").body()
    }

    suspend fun ambil(id: Int): LaporanDto {
        logKampus("Jaringan", "GET $BASE_URL/posts/$id")
        return client.get("$BASE_URL/posts/$id").body()
    }

    suspend fun kirim(baru: LaporanBaruDto): LaporanDto {
        logKampus("Jaringan", "POST $BASE_URL/posts")
        return client.post("$BASE_URL/posts") {
            contentType(ContentType.Application.Json)
            setBody(baru)
        }.body()
    }
}
