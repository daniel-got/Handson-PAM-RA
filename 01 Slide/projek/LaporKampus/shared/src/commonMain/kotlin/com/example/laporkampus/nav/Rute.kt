package com.example.laporkampus.nav

import kotlinx.serialization.Serializable

sealed interface RuteTab

@Serializable
data object RuteBeranda : RuteTab

@Serializable
data object RuteAsisten : RuteTab

@Serializable
data object RuteProfil : RuteTab

@Serializable
data class RuteDetail(val id: Int)

@Serializable
data class RuteForm(
    val kategori: String = "",
    val lokasi: String = "",
    val urgensi: String = "",
    val deskripsi: String = "",
)
