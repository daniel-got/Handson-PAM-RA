package com.example.laporkampus

import androidx.compose.ui.window.ComposeUIViewController
import com.example.laporkampus.data.DriverFactory
import org.koin.dsl.module

fun MainViewController() = ComposeUIViewController {
    App(
        modulPlatform = module {
            single { DriverFactory() }
        },
    )
}