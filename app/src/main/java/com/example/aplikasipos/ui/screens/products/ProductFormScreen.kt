package com.example.aplikasipos.ui.screens.products

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.example.aplikasipos.data.model.Category
import com.example.aplikasipos.data.model.Product
import com.example.aplikasipos.ui.components.*
import com.example.aplikasipos.ui.viewmodel.ProductViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(
    productId: String?,
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    productViewModel: ProductViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var minStock by remember { mutableStateOf("5") }
    var barcode by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isUploadingImage by remember { mutableStateOf(false) }
    
    var showCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }

    var showDeleteCategoryDialog by remember { mutableStateOf(false) }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }
    
    val categories by productViewModel.categories.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                pickedImageUri = uri
                isUploadingImage = true
                scope.launch {
                    try {
                        val inputStream = context.contentResolver.openInputStream(uri)
                        if (inputStream == null) {
                            isUploadingImage = false
                            errorMessage = "Gagal membuka file gambar"
                            showErrorDialog = true
                            return@launch
                        }

                        val dir = File(context.filesDir, "product_images").apply { mkdirs() }
                        val safeHint = productId?.takeIf { it.isNotBlank() } ?: "new"
                        val file = File(dir, "${safeHint}_${System.currentTimeMillis()}.jpg")
                        inputStream.use { input ->
                            file.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }

                        val localUri = file.toUri()
                        pickedImageUri = localUri
                        imageUrl = localUri.toString()
                        isUploadingImage = false
                    } catch (e: Exception) {
                        isUploadingImage = false
                        errorMessage = e.message ?: "Gagal upload gambar"
                        showErrorDialog = true
                    }
                }
            }
        }
    )
    
    // Load product data if editing
    LaunchedEffect(productId) {
        if (productId != null) {
            scope.launch {
                productViewModel.getProductById(productId).onSuccess { product ->
                    product?.let {
                        name = it.name
                        description = it.description
                        category = it.category
                        price = it.price.toString()
                        cost = it.cost.toString()
                        stock = it.stock.toString()
                        minStock = it.minStock.toString()
                        barcode = it.barcode
                        sku = it.sku
                        imageUrl = it.imageUrl
                    }
                }
            }
        }
    }
    
    if (showSuccessDialog) {
        SuccessDialog(
            message = if (productId == null) "Produk berhasil ditambahkan" else "Produk berhasil diperbarui",
            onDismiss = {
                showSuccessDialog = false
                onSuccess()
            }
        )
    }
    
    if (showErrorDialog) {
        ErrorDialog(
            message = errorMessage,
            onDismiss = { showErrorDialog = false }
        )
    }
    
    if (showCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text("Tambah Kategori Baru") },
            text = {
                CustomTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = "Nama Kategori",
                    placeholder = "Contoh: Makanan, Minuman"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newCategoryName.isNotBlank()) {
                            val newCategory = Category(name = newCategoryName)
                            productViewModel.addCategory(newCategory) { success, message ->
                                if (success) {
                                    category = newCategoryName
                                    newCategoryName = ""
                                    showCategoryDialog = false
                                } else {
                                    errorMessage = message
                                    showErrorDialog = true
                                }
                            }
                        }
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCategoryDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showDeleteCategoryDialog && categoryToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteCategoryDialog = false
                categoryToDelete = null
            },
            icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Hapus Kategori") },
            text = { Text("Hapus kategori '${categoryToDelete?.name}'? Produk yang sudah memakai kategori ini tidak akan berubah.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val target = categoryToDelete
                        if (target != null) {
                            productViewModel.deleteCategory(target.id) { success, message ->
                                if (success) {
                                    if (category == target.name) category = ""
                                    showDeleteCategoryDialog = false
                                    categoryToDelete = null
                                } else {
                                    errorMessage = message
                                    showErrorDialog = true
                                }
                            }
                        }
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteCategoryDialog = false
                        categoryToDelete = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (productId == null) "Tambah Produk" else "Edit Produk") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gambar Produk",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable(enabled = !isUploadingImage) {
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val previewModel = pickedImageUri ?: imageUrl.takeIf { it.isNotBlank() }
                        if (previewModel != null) {
                            AsyncImage(
                                model = previewModel,
                                contentDescription = "Gambar produk",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Ketuk untuk pilih gambar",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (isUploadingImage) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            imagePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isUploadingImage,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Upload,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (imageUrl.isBlank() && pickedImageUri == null) "Upload Gambar" else "Ganti Gambar")
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Informasi Dasar", style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                    }
                    
                    CustomTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Nama Produk *",
                        placeholder = "Masukkan nama produk",
                        leadingIcon = Icons.Default.Inventory2
                    )

                    // Category Dropdown
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kategori *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true),
                            leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                            singleLine = true
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.name) },
                                    onClick = {
                                        category = cat.name
                                        expanded = false
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = {
                                                expanded = false
                                                categoryToDelete = cat
                                                showDeleteCategoryDialog = true
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Hapus kategori",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("+ Tambah Kategori Baru") },
                                onClick = {
                                    expanded = false
                                    showCategoryDialog = true
                                },
                                leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) }
                            )
                        }
                    }
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isCompact = maxWidth < 420.dp

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Harga & Stok",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                            )
                        }

                        if (isCompact) {
                            CustomTextField(
                                value = price,
                                onValueChange = { price = it },
                                label = "Harga Jual *",
                                placeholder = "0",
                                leadingIcon = Icons.Default.AttachMoney,
                                keyboardType = KeyboardType.Number
                            )

                            CustomTextField(
                                value = cost,
                                onValueChange = { cost = it },
                                label = "Harga Modal",
                                placeholder = "0",
                                leadingIcon = Icons.Default.MoneyOff,
                                keyboardType = KeyboardType.Number
                            )

                            CustomTextField(
                                value = stock,
                                onValueChange = { stock = it },
                                label = "Stok *",
                                placeholder = "0",
                                leadingIcon = Icons.Default.Inventory,
                                keyboardType = KeyboardType.Number
                            )

                            CustomTextField(
                                value = minStock,
                                onValueChange = { minStock = it },
                                label = "Stok Minimum",
                                placeholder = "5",
                                keyboardType = KeyboardType.Number
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CustomTextField(
                                    value = price,
                                    onValueChange = { price = it },
                                    label = "Harga Jual *",
                                    placeholder = "0",
                                    leadingIcon = Icons.Default.AttachMoney,
                                    keyboardType = KeyboardType.Number,
                                    modifier = Modifier.weight(1f)
                                )

                                CustomTextField(
                                    value = cost,
                                    onValueChange = { cost = it },
                                    label = "Harga Modal",
                                    placeholder = "0",
                                    leadingIcon = Icons.Default.MoneyOff,
                                    keyboardType = KeyboardType.Number,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CustomTextField(
                                    value = stock,
                                    onValueChange = { stock = it },
                                    label = "Stok *",
                                    placeholder = "0",
                                    leadingIcon = Icons.Default.Inventory,
                                    keyboardType = KeyboardType.Number,
                                    modifier = Modifier.weight(1f)
                                )

                                CustomTextField(
                                    value = minStock,
                                    onValueChange = { minStock = it },
                                    label = "Stok Minimum",
                                    placeholder = "5",
                                    keyboardType = KeyboardType.Number,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
            
            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = "Batal",
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                )
                
                PrimaryButton(
                    text = "Simpan",
                    onClick = {
                        // Validation
                        if (name.isBlank() || category.isBlank() || price.isBlank() || stock.isBlank()) {
                            errorMessage = "Mohon isi semua field yang wajib (*)"
                            showErrorDialog = true
                            return@PrimaryButton
                        }
                        
                        val product = Product(
                            id = productId ?: "",
                            name = name,
                            description = description,
                            category = category,
                            price = price.toDoubleOrNull() ?: 0.0,
                            cost = cost.toDoubleOrNull() ?: 0.0,
                            stock = stock.toIntOrNull() ?: 0,
                            minStock = minStock.toIntOrNull() ?: 5,
                            barcode = barcode,
                            sku = sku,
                            imageUrl = imageUrl
                        )
                        
                        if (productId == null) {
                            productViewModel.addProduct(product) { success, message ->
                                if (success) {
                                    showSuccessDialog = true
                                } else {
                                    errorMessage = message
                                    showErrorDialog = true
                                }
                            }
                        } else {
                            productViewModel.updateProduct(product) { success, message ->
                                if (success) {
                                    showSuccessDialog = true
                                } else {
                                    errorMessage = message
                                    showErrorDialog = true
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Save
                )
            }
        }
    }
}

// Extension function to get product by ID
suspend fun ProductViewModel.getProductById(productId: String): Result<com.example.aplikasipos.data.model.Product?> {
    return com.example.aplikasipos.data.repository.ProductRepository().getProductById(productId)
}

