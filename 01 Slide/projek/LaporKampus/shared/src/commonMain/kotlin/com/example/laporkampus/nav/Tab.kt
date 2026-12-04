package com.example.laporkampus.nav

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.laporkampus.ui.komponen.IkonKampus

data class Tab(
    val label: String,
    val ikon: ImageVector,
    val rute: RuteTab,
)

val TAB = listOf(
    Tab("Beranda", IkonKampus.Beranda, RuteBeranda),
    Tab("Asisten", IkonKampus.Asisten, RuteAsisten),
    Tab("Profil", IkonKampus.Profil, RuteProfil),
)
