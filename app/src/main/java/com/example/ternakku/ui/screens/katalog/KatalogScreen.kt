package com.example.ternakku.ui.screens.katalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.di.ServiceLocator
import com.example.ternakku.di.viewModelFactory
import com.example.ternakku.ui.components.ConfirmDialog
import com.example.ternakku.ui.components.EmptyState
import com.example.ternakku.ui.components.FullScreenError
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.ui.common.UiState
import com.example.ternakku.ui.util.toRupiah
import com.example.ternakku.ui.util.toTanggalTampil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogScreen(
    onItemClick: (Hewan) -> Unit,
    onAddClick: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: KatalogViewModel = viewModel(
        factory = viewModelFactory {
            KatalogViewModel(ServiceLocator.katalogRepository, ServiceLocator.tokenManager)
        }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val username by viewModel.username.collectAsStateWithLifecycle()

    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    // Dipanggil ulang setiap kembali dari layar Detail/Form agar data selalu sinkron.
    LaunchedEffect(Unit) { viewModel.load() }

    LaunchedEffect(uiState.loggedOut) {
        if (uiState.loggedOut) onLoggedOut()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "TernakKU",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Halo, $username",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.load() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Keluar"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah Hewan") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Cari nama atau jenis hewan...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (uiState.query.isNotBlank()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KatalogFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = uiState.filter == filter,
                        onClick = { viewModel.onFilterChange(filter) },
                        label = { Text(filter.label) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Katalog Hewan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (uiState.isFilterActive) {
                        "${uiState.visibleItems.size} dari ${uiState.totalItems} hewan"
                    } else {
                        "${uiState.totalItems} hewan"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (uiState.isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (val content = uiState.content) {
                    is UiState.Idle, is UiState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }

                    is UiState.Error -> {
                        FullScreenError(
                            message = content.message,
                            onRetry = { viewModel.load() },
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is UiState.Success -> {
                        if (uiState.visibleItems.isEmpty()) {
                            EmptyState(
                                icon = Icons.AutoMirrored.Filled.List,
                                title = if (uiState.isFilterActive) {
                                    "Hewan tidak ditemukan"
                                } else {
                                    "Belum ada data hewan"
                                },
                                subtitle = if (uiState.isFilterActive) {
                                    "Coba kata kunci lain atau reset filter."
                                } else {
                                    "Tambahkan hewan pertama Anda ke katalog TernakKU."
                                },
                                modifier = Modifier.align(Alignment.Center),
                                actionLabel = if (uiState.isFilterActive) "Reset Filter" else "Tambah Hewan",
                                onAction = {
                                    if (uiState.isFilterActive) viewModel.resetFilter() else onAddClick()
                                }
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 4.dp,
                                    bottom = 96.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(items = uiState.visibleItems, key = { it.id }) { hewan ->
                                    HewanCard(hewan = hewan, onClick = { onItemClick(hewan) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = "Keluar dari akun?",
            message = "Token akan dihapus dari perangkat dan Anda harus login kembali untuk mengakses katalog.",
            confirmLabel = "Keluar",
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun HewanCard(
    hewan: Hewan,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emojiUntukJenis(hewan.jenis), fontSize = 26.sp)
            }

            Spacer(Modifier.size(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${hewan.jenis} • ${hewan.tanggalLahir.toTanggalTampil()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = hewan.harga.toRupiah(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.size(8.dp))
            StatusBadge(isTersedia = hewan.isTersedia)
        }
    }
}

private fun emojiUntukJenis(jenis: String): String {
    val value = jenis.lowercase()
    return when {
        value.contains("sapi") -> "🐄"
        value.contains("kambing") -> "🐐"
        value.contains("domba") -> "🐑"
        value.contains("ayam") -> "🐔"
        value.contains("bebek") -> "🦆"
        value.contains("kuda") -> "🐴"
        value.contains("kerbau") -> "🐃"
        value.contains("babi") -> "🐖"
        else -> "🐾"
    }
}
