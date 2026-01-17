package com.example.aplikasipos.ui.screens.settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aplikasipos.data.repository.DataDeletionRepository
import com.example.aplikasipos.ui.theme.ThemeManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    isDarkMode: Boolean,
    onThemeChanged: (Boolean) -> Unit,
    onOpenUserProfile: () -> Unit,
    onOpenStoreProfile: () -> Unit,
    onOpenTransactionHistory: () -> Unit,
    onOpenBackupRestore: () -> Unit,
    onOpenHelpFaq: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val dataDeletionRepository = remember { DataDeletionRepository() }

    var showClearDataDialog by remember { mutableStateOf(false) }
    var showClearDataErrorDialog by remember { mutableStateOf(false) }
    var clearDataErrorMessage by remember { mutableStateOf("") }

    var isDeletingData by remember { mutableStateOf(false) }
    var showClearDataSuccessDialog by remember { mutableStateOf(false) }

    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Hapus Data Penjualan & Produk") },
            text = {
                Text(
                    "Ini akan menghapus data Penjualan (transaksi & rekap harian) dan data Produk (produk & kategori) dari database. Data akun/login tidak dihapus. Lanjutkan?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDataDialog = false
                        isDeletingData = true
                        scope.launch {
                            val result = dataDeletionRepository.deleteSalesAndProductsData()
                            isDeletingData = false
                            if (result.isSuccess) {
                                showClearDataSuccessDialog = true
                            } else {
                                clearDataErrorMessage = result.exceptionOrNull()?.message
                                    ?: "Gagal menghapus data. Coba ulangi."
                                showClearDataErrorDialog = true
                            }
                        }
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (isDeletingData) {
        AlertDialog(
            onDismissRequest = { /* block dismiss */ },
            icon = {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 3.dp
                )
            },
            title = { Text("Menghapus Data...") },
            text = { Text("Mohon tunggu, proses ini bisa beberapa saat.") },
            confirmButton = {}
        )
    }

    if (showClearDataSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataSuccessDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Berhasil") },
            text = { Text("Data penjualan & produk berhasil dihapus.") },
            confirmButton = {
                TextButton(onClick = { showClearDataSuccessDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    if (showClearDataErrorDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataErrorDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Gagal") },
            text = { Text(clearDataErrorMessage) },
            confirmButton = {
                TextButton(onClick = { showClearDataErrorDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Logout") },
            text = { Text("Keluar dari akun sekarang?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Logout", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
    
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(paddingValues),
            contentPadding = PaddingValues(0.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    SettingsItem(
                        icon = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                        title = "Mode Gelap",
                        subtitle = "",
                        trailing = {
                            Switch(
                                checked = isDarkMode,
                                onCheckedChange = { enabled ->
                                    scope.launch {
                                        ThemeManager.setDarkMode(context, enabled)
                                        onThemeChanged(enabled)
                                    }
                                }
                            )
                        }
                    )
                    ItemDivider()
                    SettingsItem(
                        icon = Icons.Default.Person,
                        title = "Profil Pengguna",
                        subtitle = "",
                        onClick = onOpenUserProfile
                    )
                    ItemDivider()
                    SettingsItem(
                        icon = Icons.Default.Store,
                        title = "Profil Toko",
                        subtitle = "",
                        onClick = onOpenStoreProfile
                    )
                    ItemDivider()
                    SettingsItem(
                        icon = Icons.Default.History,
                        title = "History Transaksi",
                        subtitle = "",
                        onClick = onOpenTransactionHistory
                    )
                    ItemDivider()
                    SettingsItem(
                        icon = Icons.Default.DeleteForever,
                        title = "Hapus Data",
                        subtitle = "",
                        onClick = { showClearDataDialog = true }
                    )

                    SectionGap()
                    SettingsItem(
                        icon = Icons.AutoMirrored.Filled.Help,
                        title = "Bantuan & FAQ",
                        subtitle = "",
                        onClick = onOpenHelpFaq
                    )
                    ItemDivider()
                    SettingsItem(
                        icon = Icons.Default.PrivacyTip,
                        title = "Kebijakan Privasi",
                        subtitle = "",
                        onClick = onOpenPrivacyPolicy
                    )

                    ItemDivider()

                    SettingsItem(
                        icon = Icons.Default.Info,
                        title = "Versi Aplikasi",
                        subtitle = "1.0.0",
                        onClick = {}
                    )

                    ItemDivider()

                    SettingsItem(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        title = "Logout",
                        subtitle = "",
                        onClick = { showLogoutDialog = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        content()
    }
}

@Composable
private fun ItemDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    )
}

@Composable
private fun SectionGap() {
    HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    )
}

@Composable
private fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
        
        if (trailing != null) {
            trailing()
        } else if (onClick != null) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )
        }
    }
}
