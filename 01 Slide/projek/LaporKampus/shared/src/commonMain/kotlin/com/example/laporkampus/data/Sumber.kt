package com.example.laporkampus.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

interface Sumber<T> {
    suspend fun semua(): List<T>
    suspend fun ambil(id: Int): T
    fun pantau(id: Int): Flow<T>
    fun pantauSemua(): Flow<List<T>>
    suspend fun kirim(baru: T): T
    suspend fun segarkan()
}

suspend fun <T> muatAman(id: Int, sumber: Sumber<T>): Result<T> {
    if (id <= 0) {
        return Result.failure(IllegalArgumentException("ID laporan harus lebih dari 0"))
    }
    return try {
        Result.success(sumber.ambil(id))
    } catch (e: CancellationException) {
        throw e
    } catch (_: NoSuchElementException) {
        Result.failure(Exception("Laporan #$id tidak ditemukan"))
    } catch (_: Exception) {
        Result.failure(Exception("Gagal memuat laporan #$id"))
    }
}


