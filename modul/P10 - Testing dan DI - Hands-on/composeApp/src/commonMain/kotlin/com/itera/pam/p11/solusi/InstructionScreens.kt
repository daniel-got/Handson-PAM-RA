package com.itera.pam.p11.solusi

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Layar instruksional untuk Solusi Hands-on Pertemuan 11 (file test ada di commonTest/.../p11/solusi/)

@Composable
fun Handson1ScreenSolusi() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Solusi 1: Unit Test Dasar — Counter")
        Text("File test: composeApp/src/commonTest/kotlin/.../p11/solusi/CounterTest.kt")
        Text("Jalankan dengan `./gradlew :composeApp:desktopTest --tests \"com.itera.pam.p11.solusi.*\"`.")
    }
}

@Composable
fun Handson2ScreenSolusi() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Solusi 2: Test Double — Fake ClockProvider")
        Text("File test: composeApp/src/commonTest/kotlin/.../p11/solusi/SessionLoggerTest.kt")
        Text("Menggunakan FakeClockProvider dengan delegasi `TimeSource by source` ke TestTimeSource.")
    }
}

@Composable
fun Handson3ScreenSolusi() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Solusi 3: Koin DI Module")
        Text("File test: composeApp/src/commonTest/kotlin/.../p11/solusi/KoinModuleTest.kt")
        Text("Memverifikasi resolusi `Counter` dan `SessionLogger` dari `appModule` via KoinTest.")
    }
}
