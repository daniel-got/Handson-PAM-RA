package com.itera.pam.p9.solusi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p9.di.GreetingRepository
import org.koin.compose.koinInject

// Hands-on 3: Dependency Injection dengan Koin

@Composable
fun Handson3ScreenSolusi() {
    val repository = koinInject<GreetingRepository>()

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 3: Dependency Injection dengan Koin")
        Text(repository.greeting())
    }
}
