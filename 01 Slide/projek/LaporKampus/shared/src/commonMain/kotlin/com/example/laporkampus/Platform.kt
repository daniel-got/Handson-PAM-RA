package com.example.laporkampus

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

fun sapaan(platform: Platform = getPlatform()): String =
    "LaporKampus berjalan di ${platform.name}"