package com.example.aplikasipos.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.aplikasipos.data.model.Discount
import com.example.aplikasipos.data.model.DiscountType

@Composable
fun DiscountDialog(
    currentDiscount: Discount = Discount(),
    subtotal: Double,
    onDismiss: () -> Unit,
    onApply: (Discount) -> Unit
) {
    var selectedType by remember { mutableStateOf(currentDiscount.type) }
    var discountValue by remember { mutableStateOf(currentDiscount.value.toString()) }
    var discountName by remember { mutableStateOf(currentDiscount.name) }
    
    val calculatedDiscount = remember(selectedType, discountValue, subtotal) {
        val value = discountValue.toDoubleOrNull() ?: 0.0
        when (selectedType) {
            DiscountType.PERCENTAGE -> (subtotal * value / 100).coerceAtMost(subtotal)
            DiscountType.NOMINAL -> value.coerceAtMost(subtotal)
            else -> 0.0
        }
    }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tambah Diskon",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Discount Type Selection
                Text(
                    text = "Tipe Diskon",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiscountTypeChip(
                        label = "Persentase (%)",
                        icon = Icons.Default.Percent,
                        selected = selectedType == DiscountType.PERCENTAGE,
                        onClick = { selectedType = DiscountType.PERCENTAGE },
                        modifier = Modifier.weight(1f)
                    )
                    
                    DiscountTypeChip(
                        label = "Nominal (Rp)",
                        icon = Icons.Default.AttachMoney,
                        selected = selectedType == DiscountType.NOMINAL,
                        onClick = { selectedType = DiscountType.NOMINAL },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Discount Value Input
                OutlinedTextField(
                    value = discountValue,
                    onValueChange = { 
                        if (it.isEmpty() || it.matches(Regex("^\\d+\\.?\\d*$"))) {
                            discountValue = it
                        }
                    },
                    label = { 
                        Text(
                            if (selectedType == DiscountType.PERCENTAGE) 
                                "Persentase (%)" 
                            else 
                                "Nominal (Rp)"
                        ) 
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            imageVector = if (selectedType == DiscountType.PERCENTAGE) 
                                Icons.Default.Percent 
                            else 
                                Icons.Default.Money,
                            contentDescription = null
                        )
                    },
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Discount Name (Optional)
                OutlinedTextField(
                    value = discountName,
                    onValueChange = { discountName = it },
                    label = { Text("Nama Diskon (Opsional)") },
                    placeholder = { Text("Misal: Promo Ramadan") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Filled.Label, contentDescription = null)
                    },
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Discount Preview
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Subtotal",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Rp ${String.format("%,.0f", subtotal)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        
                        if (calculatedDiscount > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Diskon",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "- Rp ${String.format("%,.0f", calculatedDiscount)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Total",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Rp ${String.format("%,.0f", subtotal - calculatedDiscount)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (currentDiscount.type != DiscountType.NONE) {
                        OutlinedButton(
                            onClick = {
                                onApply(Discount(DiscountType.NONE, 0.0, ""))
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Hapus")
                        }
                    }
                    
                    Button(
                        onClick = {
                            val value = discountValue.toDoubleOrNull() ?: 0.0
                            if (value > 0) {
                                onApply(Discount(selectedType, value, discountName))
                                onDismiss()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = (discountValue.toDoubleOrNull() ?: 0.0) > 0
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Terapkan")
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscountTypeChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(label, style = MaterialTheme.typography.bodySmall)
            }
        },
        modifier = modifier
    )
}
