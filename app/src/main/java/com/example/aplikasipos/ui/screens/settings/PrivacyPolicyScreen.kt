package com.example.aplikasipos.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kebijakan Privasi") },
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
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Ringkasan kebijakan privasi aplikasi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }

            item {
                PolicySection(
                    title = "Data yang diproses",
                    body = "Aplikasi dapat memproses data transaksi, produk, dan informasi operasional toko agar fitur POS dapat berjalan."
                )
            }

            item {
                PolicySection(
                    title = "Penggunaan data",
                    body = "Data digunakan untuk menampilkan transaksi, laporan, dan membantu operasional toko."
                )
            }

            item {
                PolicySection(
                    title = "Penyimpanan",
                    body = "Data dapat disimpan di perangkat dan/atau layanan backend sesuai konfigurasi aplikasi."
                )
            }

            item {
                PolicySection(
                    title = "Pertanyaan",
                    body = "Jika Anda memiliki pertanyaan terkait privasi, silakan hubungi pengelola aplikasi."
                )
            }

            item {
                HorizontalDivider()
                Text(
                    text = "Catatan: Konten ini adalah ringkasan. Silakan sesuaikan dengan kebijakan privasi resmi bisnis/aplikasi Anda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun PolicySection(
    title: String,
    body: String
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold
    )
    Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
    )
}
