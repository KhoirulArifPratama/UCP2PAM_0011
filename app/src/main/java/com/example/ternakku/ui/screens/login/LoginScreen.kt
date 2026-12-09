package com.example.ternakku.ui.screens.login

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.BuildConfig
import com.example.ternakku.R
import com.example.ternakku.di.ServiceLocator
import com.example.ternakku.di.viewModelFactory
import com.example.ternakku.ui.components.ErrorBanner
import com.example.ternakku.ui.components.NoticeBanner
import com.example.ternakku.ui.components.PrimaryButton
import com.example.ternakku.ui.common.UiState
import com.example.ternakku.ui.util.Validators
import com.example.ternakku.ui.util.rememberLocalNetworkPermission

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: LoginViewModel = viewModel(
        factory = viewModelFactory {
            LoginViewModel(ServiceLocator.authRepository, ServiceLocator.tokenManager)
        }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val localNetwork = rememberLocalNetworkPermission()

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }
    var permissionDenied by rememberSaveable { mutableStateOf(false) }

    val isLoading = uiState is UiState.Loading
    val errorMessage = (uiState as? UiState.Error)?.message

    LaunchedEffect(uiState) {
        if (uiState is UiState.Success) onLoginSuccess()
    }

    fun requestPermissionThenLogin() {
        localNetwork.request { granted ->
            permissionDenied = !granted
            if (granted) viewModel.login(email, password)
        }
    }

    fun submit() {
        val emailValidation = Validators.email(email)
        val passwordValidation = Validators.password(password)
        emailError = emailValidation
        passwordError = passwordValidation
        if (emailValidation != null || passwordValidation != null) return

        if (localNetwork.isRequired && !localNetwork.isGranted) {
            requestPermissionThenLogin()
        } else {
            viewModel.login(email, password)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 480.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(176.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 10.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_bulat),
                    contentDescription = "Logo TernakKU",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "TernakKU",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Sistem Manajemen Peternakan",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Masuk ke akun",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (localNetwork.isRequired && !localNetwork.isGranted) {
                        NoticeBanner(
                            message = if (permissionDenied) {
                                "Izin akses jaringan lokal ditolak. Buka Pengaturan aplikasi lalu " +
                                    "izinkan akses jaringan lokal agar TernakKU bisa terhubung ke server."
                            } else {
                                "Android membutuhkan izin akses jaringan lokal agar TernakKU " +
                                    "bisa menghubungi server di ${BuildConfig.BASE_URL}."
                            },
                            actionLabel = "Izinkan",
                            onAction = {
                                localNetwork.request { granted -> permissionDenied = !granted }
                            },
                            secondaryActionLabel = "Pengaturan",
                            onSecondaryAction = { localNetwork.openSettings() }
                        )
                    }

                    if (errorMessage != null) {
                        ErrorBanner(message = errorMessage)
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = null
                            viewModel.clearError()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Email") },
                        placeholder = { Text("nama@email.com") },
                        singleLine = true,
                        isError = emailError != null,
                        supportingText = emailError?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        enabled = !isLoading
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
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                        enabled = !isLoading
                    )

                    PrimaryButton(
                        text = "Masuk",
                        onClick = { submit() },
                        loading = isLoading
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            TextButton(
                onClick = onNavigateToRegister,
                enabled = !isLoading
            ) {
                Text("Belum punya akun? Daftar di sini")
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Server: ${BuildConfig.BASE_URL}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                textAlign = TextAlign.Center
            )
        }
    }
}
