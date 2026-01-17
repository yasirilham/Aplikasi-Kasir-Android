package com.example.aplikasipos.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasipos.R
import com.example.aplikasipos.ui.components.*
import com.example.aplikasipos.ui.viewmodel.AuthState
import com.example.aplikasipos.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    onSignUpSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    val authState by authViewModel.authState.collectAsState()
    
    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Success -> {
                if (state.user != null) {
                    onSignUpSuccess()
                }
            }
            is AuthState.Error -> {
                showError = true
                errorMessage = state.message
            }
            else -> {}
        }
    }
    
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Logo and Header
                val titleFontSize: TextUnit = MaterialTheme.typography.headlineLarge.fontSize
                val effectiveTitleSize = if (titleFontSize == TextUnit.Unspecified) 32.sp else titleFontSize
                val logoSize = with(androidx.compose.ui.platform.LocalDensity.current) {
                    (effectiveTitleSize * 2.6f).toDp()
                }.coerceIn(72.dp, 104.dp)

                Image(
                    painter = painterResource(id = R.drawable.ksr_icon),
                    contentDescription = "Logo",
                    modifier = Modifier.size(logoSize),
                    contentScale = ContentScale.Fit
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Daftar Akun Baru",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Buat akun untuk mengakses sistem POS",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                
                Spacer(modifier = Modifier.height(48.dp))
                
                // SignUp Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Text(
                            text = "Informasi Akun",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "Isi data di bawah untuk membuat akun",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        // Name Field
                        CustomTextField(
                            value = name,
                            onValueChange = { 
                                name = it
                                showError = false
                            },
                            label = "Nama Lengkap",
                            placeholder = "Masukkan nama lengkap",
                            leadingIcon = Icons.Default.Person,
                            keyboardType = KeyboardType.Text,
                            isError = showError && name.isBlank()
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Email Field
                        CustomTextField(
                            value = email,
                            onValueChange = { 
                                email = it
                                showError = false
                            },
                            label = "Email",
                            placeholder = "masukkan@email.com",
                            leadingIcon = Icons.Default.Email,
                            keyboardType = KeyboardType.Email,
                            isError = showError && email.isBlank()
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Password Field
                        CustomTextField(
                            value = password,
                            onValueChange = { 
                                password = it
                                showError = false
                            },
                            label = "Password",
                            placeholder = "Minimal 6 karakter",
                            leadingIcon = Icons.Default.Lock,
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (passwordVisible) "Sembunyikan password" else "Tampilkan password"
                                    )
                                }
                            },
                            isPassword = !passwordVisible,
                            keyboardType = KeyboardType.Password,
                            isError = showError && password.isBlank()
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Confirm Password Field
                        CustomTextField(
                            value = confirmPassword,
                            onValueChange = { 
                                confirmPassword = it
                                showError = false
                            },
                            label = "Konfirmasi Password",
                            placeholder = "Masukkan ulang password",
                            leadingIcon = Icons.Default.Lock,
                            trailingIcon = {
                                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                    Icon(
                                        imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (confirmPasswordVisible) "Sembunyikan password" else "Tampilkan password"
                                    )
                                }
                            },
                            isPassword = !confirmPasswordVisible,
                            keyboardType = KeyboardType.Password,
                            isError = showError && confirmPassword.isBlank()
                        )
                        
                        if (showError && errorMessage.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.errorContainer)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = errorMessage,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        // SignUp Button
                        PrimaryButton(
                            text = if (authState is AuthState.Loading) "Memproses..." else "Daftar",
                            onClick = {
                                when {
                                    name.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank() -> {
                                        showError = true
                                        errorMessage = "Mohon isi semua field"
                                    }
                                    password.length < 6 -> {
                                        showError = true
                                        errorMessage = "Password minimal 6 karakter"
                                    }
                                    password != confirmPassword -> {
                                        showError = true
                                        errorMessage = "Password tidak sama"
                                    }
                                    else -> {
                                        showError = false
                                        authViewModel.signUp(email, password, name)
                                    }
                                }
                            },
                            enabled = authState !is AuthState.Loading,
                            icon = if (authState is AuthState.Loading) null else Icons.Default.PersonAdd
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Navigate to Login
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sudah punya akun?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            TextButton(
                                onClick = onNavigateToLogin
                            ) {
                                Text(
                                    text = "Masuk",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
