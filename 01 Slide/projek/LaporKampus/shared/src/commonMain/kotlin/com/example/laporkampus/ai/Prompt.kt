package com.example.laporkampus.ai

import com.example.laporkampus.model.GEDUNG
import com.example.laporkampus.model.KATEGORI
import com.example.laporkampus.model.URGENSI

fun susunPrompt(deskripsi: String): String = """
    |Peran: Kamu adalah asisten petugas fasilitas kampus ITERA yang bertugas mengelompokkan laporan kerusakan fasilitas.
    |
    |Konteks:
    |- Pilihan gedung: ${GEDUNG.joinToString(", ")}
    |- Pilihan kategori: ${KATEGORI.joinToString(", ")}
    |- Pilihan urgensi: ${URGENSI.joinToString(", ")}
    |- Aturan urgensi: Tetapkan urgensi "Tinggi" jika kerusakan membahayakan keselamatan (misalnya korsleting listrik, bau asap/gas, plafon rawan jatuh, atau kebocoran air dekat instalasi listrik). Tetapkan "Rendah" untuk gangguan ringan yang tidak menghambat perkuliahan, dan "Sedang" untuk gangguan fasilitas kuliah lainnya.
    |- Jaga privasi: jangan memproses, meminta, atau mengarang identitas pribadi pelapor.
    |
    |Format keluaran:
    |Jawab HANYA dengan satu objek JSON valid tanpa teks tambahan atau blok markdown, menggunakan kunci:
    |"kategori", "gedung", "urgensi", dan "alasan" (penjelasan singkat 1 kalimat dalam bahasa Indonesia).
    |
    |Contoh:
    |Masukan: "AC di GKU 2 ruang 305 meneteskan air cukup deras di atas meja mahasiswa."
    |Keluaran: {"kategori":"AC","gedung":"GKU 2","urgensi":"Sedang","alasan":"AC bocor di GKU 2 mengganggu kenyamanan perkuliahan dan perlu perbaikan teknisi."}
    |
    |Deskripsi masalah pelapor:
    |${deskripsi.trim()}
""".trimMargin()
