package com.example.aplikasipos.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasipos.data.model.Product
import com.example.aplikasipos.data.model.Category
import com.example.aplikasipos.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ProductState {
    object Loading : ProductState()
    data class Success(val products: List<Product>) : ProductState()
    data class Error(val message: String) : ProductState()
}

class ProductViewModel : ViewModel() {
    private val repository = ProductRepository()

    private var cachedActiveProducts: List<Product> = emptyList()
    
    private val _productState = MutableStateFlow<ProductState>(ProductState.Loading)
    val productState: StateFlow<ProductState> = _productState.asStateFlow()
    
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()
    
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    init {
        loadProducts()
        loadCategories()
    }
    
    private fun loadProducts() {
        viewModelScope.launch {
            try {
                // Use all products then filter isActive on client side so older docs
                // without `isActive` field still show up (default = true in model).
                repository.getAllProducts().collect { products ->
                    cachedActiveProducts = products.filter { it.isActive }
                    _productState.value = ProductState.Success(filterProducts(cachedActiveProducts))
                }
            } catch (e: Exception) {
                _productState.value = ProductState.Error(e.message ?: "Failed to load products")
            }
        }
    }
    
    private fun loadCategories() {
        viewModelScope.launch {
            repository.getAllCategories().collect { categories ->
                _categories.value = categories
            }
        }
    }
    
    fun selectCategory(category: String?) {
        _selectedCategory.value = category
        _productState.value = ProductState.Success(filterProducts(cachedActiveProducts))
    }
    
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        _productState.value = ProductState.Success(filterProducts(cachedActiveProducts))
    }
    
    private fun filterProducts(products: List<Product>): List<Product> {
        val category = _selectedCategory.value
        val query = _searchQuery.value
        
        var filtered = products
        
        if (category != null && category.isNotEmpty()) {
            filtered = filtered.filter { it.category == category }
        }
        
        if (query.isNotEmpty()) {
            filtered = filtered.filter { 
                it.name.contains(query, ignoreCase = true) ||
                it.barcode.contains(query, ignoreCase = true)
            }
        }
        
        return filtered
    }
    
    fun addProduct(product: Product, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = repository.addProduct(product)
            if (result.isSuccess) {
                onResult(true, "Product added successfully")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Failed to add product")
            }
        }
    }
    
    fun updateProduct(product: Product, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = repository.updateProduct(product)
            if (result.isSuccess) {
                onResult(true, "Product updated successfully")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Failed to update product")
            }
        }
    }
    
    fun deleteProduct(productId: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteProduct(productId)
            if (result.isSuccess) {
                onResult(true, "Product deleted successfully")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Failed to delete product")
            }
        }
    }
    
    fun addCategory(category: Category, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = repository.addCategory(category)
            if (result.isSuccess) {
                onResult(true, "Category added successfully")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Failed to add category")
            }
        }
    }

    fun deleteCategory(categoryId: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteCategory(categoryId)
            if (result.isSuccess) {
                onResult(true, "Category deleted successfully")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Failed to delete category")
            }
        }
    }

    fun uploadProductImage(
        imageUri: Uri,
        productIdHint: String?,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.uploadProductImage(imageUri, productIdHint)
            if (result.isSuccess) {
                onResult(true, result.getOrNull().orEmpty())
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Failed to upload image")
            }
        }
    }
}

