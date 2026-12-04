package com.example.laporkampus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.laporkampus.data.DriverFactory
import org.koin.dsl.module

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val modulPlatform = module {
            single { DriverFactory(applicationContext) }
        }
        setContent {
            App(modulPlatform = modulPlatform)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}