package com.example.laporkampus

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.laporkampus.data.DriverFactory
import org.koin.dsl.module

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "LaporKampus",
    ) {
        App(
            modulPlatform = module {
                single { DriverFactory() }
            },
        )
    }
}