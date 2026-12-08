package com.example.ternakku.ui.screens.form

import android.app.DatePickerDialog
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.di.ServiceLocator
import com.example.ternakku.di.viewModelFactory
import com.example.ternakku.ui.components.ErrorBanner
import com.example.ternakku.ui.components.FullScreenError
import com.example.ternakku.ui.components.PrimaryButton
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    hewanId: Int?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: FormViewModel = viewModel(
        factory = viewModelFactory { FormViewModel(ServiceLocator.katalogRepository) }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(hewanId) {
        if (hewanId != null) viewModel.load(hewanId)
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    fun openDatePicker() {
        val calendar = Calendar.getInstance()
        uiState.tanggalLahir
            .takeIf { it.isNotBlank() }
            ?.let { tanggal ->
                runCatching {
                    SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(tanggal)
                }.getOrNull()?.let { calendar.time = it }
            }

        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val tanggal = String.format(
                    Locale.US,
                    "%04d-%02d-%02d",
                    year,
                    month + 1,
                    dayOfMonth
                )
                viewModel.onTanggalChange(tanggal)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (hewanId != null) "Edit Hewan" else "Tambah Hewan")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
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
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                uiState.loadError != null -> {
                    FullScreenError(
                        message = uiState.loadError.orEmpty(),
                        onRetry = { viewModel.retryLoad() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = if (uiState.isEdit) {
                                "Perbarui data hewan pada katalog TernakKU."
                            } else {
                                "Lengkapi data hewan untuk ditambahkan ke katalog TernakKU."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (uiState.saveError != null) {
                            ErrorBanner(message = uiState.saveError.orEmpty())
                        }

                        OutlinedTextField(
                            value = uiState.nama,
                            onValueChange = viewModel::onNamaChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Nama Hewan *") },
                            placeholder = { Text("Contoh: Sapi Limosin") },
                            singleLine = true,
                            enabled = !uiState.isSaving,
                            isError = uiState.errors[FormField.NAMA] != null,
                            supportingText = uiState.errors[FormField.NAMA]?.let { { Text(it) } },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                        )

                        OutlinedTextField(
                            value = uiState.jenis,
                            onValueChange = viewModel::onJenisChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Jenis Hewan *") },
                            placeholder = { Text("Contoh: Sapi") },
                            singleLine = true,
                            enabled = !uiState.isSaving,
                            isError = uiState.errors[FormField.JENIS] != null,
                            supportingText = uiState.errors[FormField.JENIS]?.let { { Text(it) } },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                        )

                        OutlinedTextField(
                            value = uiState.harga,
                            onValueChange = viewModel::onHargaChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Harga *") },
                            placeholder = { Text("15000000") },
                            prefix = { Text("Rp ") },
                            singleLine = true,
                            enabled = !uiState.isSaving,
                            isError = uiState.errors[FormField.HARGA] != null,
                            supportingText = uiState.errors[FormField.HARGA]?.let { { Text(it) } },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            )
                        )

                        val dateInteractionSource = remember { MutableInteractionSource() }
                        LaunchedEffect(dateInteractionSource) {
                            dateInteractionSource.interactions.collect { interaction ->
                                if (interaction is PressInteraction.Release) openDatePicker()
                            }
                        }

                        OutlinedTextField(
                            value = uiState.tanggalLahir,
                            onValueChange = viewModel::onTanggalChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                            placeholder = { Text("Opsional, contoh: 2023-05-17") },
                            singleLine = true,
                            readOnly = true,
                            enabled = !uiState.isSaving,
                            interactionSource = dateInteractionSource,
                            isError = uiState.errors[FormField.TANGGAL] != null,
                            supportingText = {
                                Text(
                                    uiState.errors[FormField.TANGGAL]
                                        ?: "Ketuk kolom untuk memilih tanggal."
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { openDatePicker() }) {
                                    Icon(
                                        Icons.Default.DateRange,
                                        contentDescription = "Pilih tanggal"
                                    )
                                }
                            }
                        )

                        Text(
                            text = "Status",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = uiState.status == Hewan.STATUS_TERSEDIA,
                                onClick = { viewModel.onStatusChange(Hewan.STATUS_TERSEDIA) },
                                label = { Text("Tersedia") },
                                enabled = !uiState.isSaving
                            )
                            FilterChip(
                                selected = uiState.status == Hewan.STATUS_TERJUAL,
                                onClick = { viewModel.onStatusChange(Hewan.STATUS_TERJUAL) },
                                label = { Text("Terjual") },
                                enabled = !uiState.isSaving
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        PrimaryButton(
                            text = if (uiState.isEdit) "Simpan Perubahan" else "Simpan Hewan",
                            onClick = { viewModel.save() },
                            loading = uiState.isSaving
                        )

                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
