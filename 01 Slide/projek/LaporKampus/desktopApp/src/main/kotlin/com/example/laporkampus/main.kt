package com.example.laporkampus

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.laporkampus.data.DriverFactory

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "LaporKampus",
    ) {
        App(driverFactory = DriverFactory())
    }
}