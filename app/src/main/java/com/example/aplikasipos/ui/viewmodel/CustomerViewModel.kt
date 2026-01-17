package com.example.aplikasipos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasipos.data.model.Customer
import com.example.aplikasipos.data.repository.CustomerRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CustomerViewModel : ViewModel() {
    private val repository = CustomerRepository()
    
    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    init {
        loadCustomers()
    }
    
    private fun loadCustomers() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getCustomersFlow()
                .catch { e ->
                    _error.value = e.message
                    _isLoading.value = false
                }
                .collect { customerList ->
                    _customers.value = customerList
                    _isLoading.value = false
                }
        }
    }
    
    fun searchCustomers(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            loadCustomers()
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            repository.searchCustomers(query)
                .catch { e ->
                    _error.value = e.message
                    _isLoading.value = false
                }
                .collect { customerList ->
                    _customers.value = customerList
                    _isLoading.value = false
                }
        }
    }
    
    fun addCustomer(customer: Customer, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.addCustomer(customer)
            _isLoading.value = false
            
            if (result.isSuccess) {
                onResult(true, "Customer berhasil ditambahkan")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Gagal menambahkan customer")
            }
        }
    }
    
    fun updateCustomer(customerId: String, customer: Customer, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.updateCustomer(customerId, customer)
            _isLoading.value = false
            
            if (result.isSuccess) {
                onResult(true, "Customer berhasil diupdate")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Gagal mengupdate customer")
            }
        }
    }
    
    fun deleteCustomer(customerId: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.deleteCustomer(customerId)
            _isLoading.value = false
            
            if (result.isSuccess) {
                onResult(true, "Customer berhasil dihapus")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Gagal menghapus customer")
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
}
