package com.example.laporkampus.data

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode

fun pesanUntuk(e: Throwable): String = when (e) {
    is HttpRequestTimeoutException -> "Server terlalu lama menjawab. Coba lagi."
    is ClientRequestException ->
        if (e.response.status == HttpStatusCode.NotFound) "Laporan tidak ditemukan."
        else "Permintaan ditolak server."

    is ServerResponseException -> "Server sedang bermasalah. Coba lagi nanti."
    else -> "Tidak bisa terhubung. Periksa internet."
}
