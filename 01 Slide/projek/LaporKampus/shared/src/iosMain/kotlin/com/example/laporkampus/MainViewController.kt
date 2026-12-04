package com.example.laporkampus

import androidx.compose.ui.window.ComposeUIViewController
import com.example.laporkampus.data.DriverFactory

fun MainViewController() = ComposeUIViewController {
    App(driverFactory = DriverFactory())
}