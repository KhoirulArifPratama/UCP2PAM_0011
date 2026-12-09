package com.example.ternakku.ui.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/**
 * Android 17 (API 37) menerapkan Local Network Protection: aplikasi yang
 * mengakses alamat jaringan lokal (termasuk 10.0.2.2 saat backend berjalan di
 * komputer host) wajib memegang izin ACCESS_LOCAL_NETWORK.
 *
 * Izin ini baru tersedia mulai API 37, sehingga di perangkat/emulator lama
 * helper ini otomatis menganggap akses sudah diizinkan dan tidak pernah
 * meminta izin yang tidak dikenal.
 */
private const val ACCESS_LOCAL_NETWORK_PERMISSION =
    "android.permission.ACCESS_LOCAL_NETWORK"

private const val LOCAL_NETWORK_PERMISSION_API = 37

val isLocalNetworkPermissionRequired: Boolean
    get() = Build.VERSION.SDK_INT >= LOCAL_NETWORK_PERMISSION_API

/** Helper izin akses jaringan lokal yang bisa dipakai di Login/Register. */
class LocalNetworkPermission internal constructor(
    val isRequired: Boolean,
    val isGranted: Boolean,
    private val requestPermission: (onResult: (Boolean) -> Unit) -> Unit,
    private val openAppSettings: () -> Unit
) {
    /** Minta izin. [onResult] dipanggil dengan status izin terbaru. */
    fun request(onResult: (Boolean) -> Unit = {}) = requestPermission(onResult)

    /** Buka halaman pengaturan aplikasi (dipakai jika izin ditolak permanen). */
    fun openSettings() = openAppSettings()
}

@Composable
fun rememberLocalNetworkPermission(): LocalNetworkPermission {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(hasLocalNetworkPermission(context)) }
    var pendingCallback by remember { mutableStateOf<((Boolean) -> Unit)?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { result ->
        granted = result || !isLocalNetworkPermissionRequired
        pendingCallback?.invoke(granted)
        pendingCallback = null
    }

    // Sinkronkan status saat kembali dari dialog izin / halaman Pengaturan.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        granted = hasLocalNetworkPermission(context)
    }

    return remember(granted) {
        LocalNetworkPermission(
            isRequired = isLocalNetworkPermissionRequired,
            isGranted = granted,
            requestPermission = { onResult ->
                if (!isLocalNetworkPermissionRequired || granted) {
                    onResult(true)
                } else {
                    pendingCallback = onResult
                    runCatching {
                        launcher.launch(ACCESS_LOCAL_NETWORK_PERMISSION)
                    }.onFailure {
                        pendingCallback = null
                        onResult(false)
                    }
                }
            },
            openAppSettings = {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
        )
    }
}

private fun hasLocalNetworkPermission(context: Context): Boolean {
    if (!isLocalNetworkPermissionRequired) return true
    return ContextCompat.checkSelfPermission(
        context,
        ACCESS_LOCAL_NETWORK_PERMISSION
    ) == PackageManager.PERMISSION_GRANTED
}
