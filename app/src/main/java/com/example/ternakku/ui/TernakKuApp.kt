package com.example.ternakku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.di.ServiceLocator
import com.example.ternakku.ui.navigation.AppNavHost
import com.example.ternakku.ui.navigation.Routes

/**
 * Root composable:
 * membaca token dari DataStore dulu, baru menentukan layar awal
 * (Login jika belum punya sesi, Katalog jika sudah login).
 */
@Composable
fun TernakKuApp() {
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        startDestination = if (ServiceLocator.tokenManager.hasSession()) {
            Routes.KATALOG
        } else {
            Routes.LOGIN
        }
    }

    if (startDestination == null) {
        SplashScreen()
    } else {
        AppNavHost(startDestination = startDestination.orEmpty())
    }
}

@Composable
private fun SplashScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "🐄", fontSize = 56.sp)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "TernakKU",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(20.dp))
            CircularProgressIndicator()
        }
    }
}
