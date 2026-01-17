package com.example.aplikasipos.ui.screens.customers

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasipos.data.model.Customer
import com.example.aplikasipos.data.model.CustomerGroup
import com.example.aplikasipos.ui.components.*
import com.example.aplikasipos.ui.viewmodel.CustomerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersScreen(
    onBack: () -> Unit,
    viewModel: CustomerViewModel = viewModel()
) {
    val customers by viewModel.customers.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manajemen Customer") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Tambah Customer")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                CustomTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchCustomers(it) },
                    label = "Cari Customer",
                    placeholder = "Nama atau nomor telepon",
                    leadingIcon = Icons.Default.Search,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            // Customer List
            when {
                isLoading && customers.isEmpty() -> {
                    LoadingStateView(
                        modifier = Modifier.fillMaxSize()
                    )
                }
                customers.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Default.People,
                        title = "Belum Ada Customer",
                        description = "Tambahkan customer untuk melacak pembelian dan loyalty points",
                        actionText = "Tambah Customer",
                        onActionClick = { showAddDialog = true },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(customers) { customer ->
                            CustomerCard(
                                customer = customer,
                                onEdit = { 
                                    selectedCustomer = customer
                                    showAddDialog = true 
                                },
                                onDelete = { 
                                    selectedCustomer = customer
                                    showDeleteDialog = true 
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Add/Edit Dialog
    if (showAddDialog) {
        CustomerFormDialog(
            customer = selectedCustomer,
            onDismiss = { 
                showAddDialog = false
                selectedCustomer = null
            },
            onSave = { customer ->
                if (selectedCustomer == null) {
                    viewModel.addCustomer(customer) { success, message ->
                        if (success) {
                            showAddDialog = false
                        }
                    }
                } else {
                    viewModel.updateCustomer(selectedCustomer!!.id, customer) { success, message ->
                        if (success) {
                            showAddDialog = false
                            selectedCustomer = null
                        }
                    }
                }
            }
        )
    }
    
    // Delete Confirmation
    if (showDeleteDialog && selectedCustomer != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Customer") },
            text = { Text("Yakin ingin menghapus ${selectedCustomer!!.name}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCustomer(selectedCustomer!!.id) { success, _ ->
                            if (success) {
                                showDeleteDialog = false
                                selectedCustomer = null
                            }
                        }
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun CustomerCard(
    customer: Customer,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = customer.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (customer.phone.isNotEmpty()) {
                        Text(
                            text = customer.phone,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    if (customer.email.isNotEmpty()) {
                        Text(
                            text = customer.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
                
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InfoChip(
                    icon = Icons.Default.Stars,
                    label = "${customer.loyaltyPoints} Poin"
                )
                InfoChip(
                    icon = Icons.Default.ShoppingBag,
                    label = "${customer.transactionCount}x"
                )
                InfoChip(
                    icon = Icons.Default.Group,
                    label = customer.customerGroup.name
                )
            }
        }
    }
}

@Composable
private fun InfoChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerFormDialog(
    customer: Customer?,
    onDismiss: () -> Unit,
    onSave: (Customer) -> Unit
) {
    var name by remember { mutableStateOf(customer?.name ?: "") }
    var email by remember { mutableStateOf(customer?.email ?: "") }
    var phone by remember { mutableStateOf(customer?.phone ?: "") }
    var address by remember { mutableStateOf(customer?.address ?: "") }
    var selectedGroup by remember { mutableStateOf(customer?.customerGroup ?: CustomerGroup.REGULAR) }
    var showGroupMenu by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (customer == null) "Tambah Customer" else "Edit Customer") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CustomTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Nama",
                    placeholder = "Nama customer",
                    leadingIcon = Icons.Default.Person
                )
                
                CustomTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Nomor Telepon",
                    placeholder = "08xxxxxxxxxx",
                    leadingIcon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone
                )
                
                CustomTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email (Opsional)",
                    placeholder = "email@example.com",
                    leadingIcon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email
                )
                
                CustomTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = "Alamat (Opsional)",
                    placeholder = "Alamat lengkap",
                    leadingIcon = Icons.Default.Home
                )
                
                // Group Selection
                ExposedDropdownMenuBox(
                    expanded = showGroupMenu,
                    onExpandedChange = { showGroupMenu = it }
                ) {
                    OutlinedTextField(
                        value = selectedGroup.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Grup Customer") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showGroupMenu) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                    )
                    ExposedDropdownMenu(
                        expanded = showGroupMenu,
                        onDismissRequest = { showGroupMenu = false }
                    ) {
                        CustomerGroup.values().forEach { group ->
                            DropdownMenuItem(
                                text = { Text(group.name) },
                                onClick = {
                                    selectedGroup = group
                                    showGroupMenu = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        val newCustomer = Customer(
                            id = customer?.id ?: "",
                            name = name,
                            email = email,
                            phone = phone,
                            address = address,
                            customerGroup = selectedGroup,
                            loyaltyPoints = customer?.loyaltyPoints ?: 0,
                            totalPurchases = customer?.totalPurchases ?: 0.0,
                            transactionCount = customer?.transactionCount ?: 0
                        )
                        onSave(newCustomer)
                    }
                },
                enabled = name.isNotBlank() && phone.isNotBlank()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
