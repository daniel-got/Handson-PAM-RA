package com.example.laporkampus.data

import kotlinx.serialization.Serializable

@Serializable
data class LaporanDto(
    val id: Int,
    val title: String,
    val body: String = "",
    val userId: Int = 1,
)

@Serializable
data class LaporanBaruDto(
    val title: String,
    val body: String,
    val userId: Int = 1,
)
