package com.example.laporkampus

fun formatLogKampus(
    komponen: String,
    pesan: String,
): String = "LaporKampus: [$komponen] $pesan"

fun logKampus(
    komponen: String,
    pesan: String,
) {
    println(formatLogKampus(komponen, pesan))
}
