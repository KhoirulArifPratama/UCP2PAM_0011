package com.example.ternakku.ui.screens.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.ternakku.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.di.ServiceLocator
import com.example.ternakku.di.viewModelFactory
import com.example.ternakku.ui.components.ConfirmDialog
import com.example.ternakku.ui.components.ErrorBanner
import com.example.ternakku.ui.components.FullScreenError
import com.example.ternakku.ui.components.InfoRow
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.ui.common.UiState
import com.example.ternakku.ui.util.toRupiah
import com.example.ternakku.ui.util.toTanggalTampil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    hewanId: Int,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit,
    viewModel: DetailViewModel = viewModel(
        factory = viewModelFactory { DetailViewModel(ServiceLocator.katalogRepository) }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(hewanId) { viewModel.load(hewanId) }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onDeleted()
    }

    // Kalau hapus gagal, tutup dialog supaya pesan error langsung terlihat.
    LaunchedEffect(uiState.deleteError) {
        if (uiState.deleteError != null) showDeleteDialog = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    val hewan = (uiState.hewan as? UiState.Success)?.data
                    if (hewan != null) {
                        IconButton(onClick = { onEdit(hewan.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState.hewan) {
                is UiState.Idle, is UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is UiState.Error -> {
                    FullScreenError(
                        message = state.message,
                        onRetry = { viewModel.load(hewanId) },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is UiState.Success -> {
                    val hewan = state.data
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .background(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = emojiUntukJenis(hewan.jenis),
                                        fontSize = 46.sp
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = hewan.nama,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = hewan.jenis,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                StatusBadge(isTersedia = hewan.isTersedia)
                                Spacer(Modifier.height(14.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ) {
                                    Text(
                                        text = hewan.harga.toRupiah(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(
                                            horizontal = 20.dp,
                                            vertical = 10.dp
                                        )
                                    )
                                }
                            }
                        }

                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                                Text(
                                    text = "Informasi Hewan",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                                )
                                InfoRow(label = "ID Katalog", value = "#${hewan.id}")
                                HorizontalDivider()
                                InfoRow(
                                    label = "Jenis",
                                    value = hewan.jenis
                                )
                                HorizontalDivider()
                                InfoRow(
                                    label = "Tanggal Lahir",
                                    value = hewan.tanggalLahir.toTanggalTampil()
                                )
                                HorizontalDivider()
                                InfoRow(
                                    label = "Harga",
                                    value = hewan.harga.toRupiah(),
                                    emphasized = true
                                )
                                HorizontalDivider()
                                InfoRow(
                                    label = "Status",
                                    value = if (hewan.isTersedia) "Tersedia" else "Terjual"
                                )
                                HorizontalDivider()
                                InfoRow(
                                    label = "Ditambahkan",
                                    value = hewan.createdAt.toTanggalTampil()
                                )
                                HorizontalDivider()
                                InfoRow(
                                    label = "Terakhir diubah",
                                    value = hewan.updatedAt.toTanggalTampil()
                                )
                            }
                        }

                        if (uiState.deleteError != null) {
                            ErrorBanner(message = uiState.deleteError.orEmpty())
                        }

                        Button(
                            onClick = { onEdit(hewan.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(Modifier.size(8.dp))
                            Text("Edit Hewan")
                        }

                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Spacer(Modifier.size(8.dp))
                            Text("Hapus Hewan")
                        }

                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    val namaHewan = (uiState.hewan as? UiState.Success)?.data?.nama.orEmpty()

    if (showDeleteDialog) {
        ConfirmDialog(
            title = "Hapus hewan ini?",
            message = "\"$namaHewan\" akan dihapus permanen dari katalog. Tindakan ini tidak dapat dibatalkan.",
            confirmLabel = "Hapus",
            loading = uiState.isDeleting,
            onConfirm = { viewModel.delete(hewanId) },
            onDismiss = {
                if (!uiState.isDeleting) {
                    showDeleteDialog = false
                    viewModel.clearDeleteError()
                }
            }
        )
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
