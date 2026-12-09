package com.example.ternakku.ui.screens.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.di.ServiceLocator
import com.example.ternakku.di.viewModelFactory
import com.example.ternakku.ui.components.ErrorBanner
import com.example.ternakku.ui.components.NoticeBanner
import com.example.ternakku.ui.components.PrimaryButton
import com.example.ternakku.ui.util.Validators
import com.example.ternakku.ui.util.rememberLocalNetworkPermission

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: RegisterViewModel = viewModel(
        factory = viewModelFactory {
            RegisterViewModel(ServiceLocator.authRepository, ServiceLocator.tokenManager)
        }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val localNetwork = rememberLocalNetworkPermission()

    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmation by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    var usernameError by rememberSaveable { mutableStateOf<String?>(null) }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmationError by rememberSaveable { mutableStateOf<String?>(null) }
    var permissionDenied by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.success) {
        if (uiState.success != null) onRegisterSuccess()
    }

    fun requestPermissionThenRegister() {
        localNetwork.request { granted ->
            permissionDenied = !granted
            if (granted) viewModel.register(username, email, password)
        }
    }

    fun submit() {
        val usernameValidation = Validators.username(username)
        val emailValidation = Validators.email(email)
        val passwordValidation = Validators.password(password)
        val confirmationValidation = Validators.confirmPassword(password, confirmation)

        usernameError = usernameValidation
        emailError = emailValidation
        passwordError = passwordValidation
        confirmationError = confirmationValidation

        val valid = listOf(
            usernameValidation,
            emailValidation,
            passwordValidation,
            confirmationValidation
        ).all { it == null }

        if (!valid) return

        if (localNetwork.isRequired && !localNetwork.isGranted) {
            requestPermissionThenRegister()
        } else {
            viewModel.register(username, email, password)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Akun") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Buat akun TernakKU",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Username minimal 3 karakter tanpa spasi, email aktif, dan password minimal 8 karakter.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (localNetwork.isRequired && !localNetwork.isGranted) {
                    NoticeBanner(
                        message = if (permissionDenied) {
                            "Izin akses jaringan lokal ditolak. Buka Pengaturan aplikasi lalu " +
                                "izinkan akses jaringan lokal agar pendaftaran bisa diproses server."
                        } else {
                            "Android membutuhkan izin akses jaringan lokal agar TernakKU " +
                                "bisa menghubungi server."
                        },
                        actionLabel = "Izinkan",
                        onAction = {
                            localNetwork.request { granted -> permissionDenied = !granted }
                        },
                        secondaryActionLabel = "Pengaturan",
                        onSecondaryAction = { localNetwork.openSettings() }
                    )
                }

                if (uiState.error != null) {
                    ErrorBanner(message = uiState.error.orEmpty())
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        usernameError = null
                        viewModel.clearError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Username") },
                    singleLine = true,
                    isError = usernameError != null,
                    supportingText = usernameError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    enabled = !uiState.isSubmitting
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = null
                        viewModel.clearError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email") },
                    singleLine = true,
                    isError = emailError != null,
                    supportingText = emailError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    enabled = !uiState.isSubmitting
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = null
                        viewModel.clearError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Password") },
                    singleLine = true,
                    isError = passwordError != null,
                    supportingText = passwordError?.let { { Text(it) } },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(onClick = { passwordVisible = !passwordVisible }) {
                            Text(
                                text = if (passwordVisible) "Sembunyi" else "Lihat",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    enabled = !uiState.isSubmitting
                )

                OutlinedTextField(
                    value = confirmation,
                    onValueChange = {
                        confirmation = it
                        confirmationError = null
                        viewModel.clearError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Konfirmasi Password") },
                    singleLine = true,
                    isError = confirmationError != null,
                    supportingText = confirmationError?.let { { Text(it) } },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    enabled = !uiState.isSubmitting
                )

                Spacer(Modifier.height(4.dp))
                PrimaryButton(
                    text = "Daftar & Masuk",
                    onClick = { submit() },
                    loading = uiState.isSubmitting
                )

                Text(
                    text = "Setelah mendaftar, Anda akan langsung masuk ke katalog.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}
