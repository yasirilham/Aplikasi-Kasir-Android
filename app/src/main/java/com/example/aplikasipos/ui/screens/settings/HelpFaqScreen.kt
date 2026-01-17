package com.example.aplikasipos.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
fun HelpFaqScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bantuan & FAQ") },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Panduan singkat untuk menggunakan aplikasi POS.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }

            item {
                FaqItem(
                    question = "Bagaimana cara menambahkan produk?",
                    answer = "Buka menu Produk → tambah produk → isi nama, kategori, harga, dan stok → simpan."
                )
            }

            item {
                FaqItem(
                    question = "Bagaimana cara melakukan penjualan?",
                    answer = "Buka menu Penjualan (POS) → pilih produk → cek keranjang → tekan Bayar → pilih metode pembayaran → konfirmasi."
                )
            }

            item {
                FaqItem(
                    question = "Bagaimana cara melihat laporan?",
                    answer = "Buka menu Laporan → pilih periode (Hari ini/Mingguan/Bulanan/Custom) → lihat ringkasan dan detail."
                )
            }

            item {
                FaqItem(
                    question = "Bagaimana cara export laporan?",
                    answer = "Di menu Laporan, gunakan tombol Export PDF atau Export Excel untuk membagikan file."
                )
            }

            item {
                HorizontalDivider()
                Text(
                    text = "Jika masih butuh bantuan, silakan hubungi admin toko atau pengelola aplikasi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }
        }
    }
}

@Composable
private fun FaqItem(
    question: String,
    answer: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = question,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = answer,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
        )
    }
}
