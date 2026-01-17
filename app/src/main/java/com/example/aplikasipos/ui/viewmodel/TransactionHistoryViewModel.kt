package com.example.aplikasipos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasipos.data.model.Transaction
import com.example.aplikasipos.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class TransactionHistoryState {
    object Loading : TransactionHistoryState()
    data class Success(val transactions: List<Transaction>) : TransactionHistoryState()
    data class Error(val message: String) : TransactionHistoryState()
}

class TransactionHistoryViewModel : ViewModel() {
    private val repository = TransactionRepository()

    private val _state = MutableStateFlow<TransactionHistoryState>(TransactionHistoryState.Loading)
    val state: StateFlow<TransactionHistoryState> = _state.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _state.value = TransactionHistoryState.Loading
            try {
                repository.getAllTransactions().collect { transactions ->
                    _state.value = TransactionHistoryState.Success(transactions)
                }
            } catch (e: Exception) {
                _state.value = TransactionHistoryState.Error(e.message ?: "Gagal memuat history transaksi")
            }
        }
    }
}
