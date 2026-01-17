package com.example.aplikasipos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasipos.data.model.StoreProfile
import com.example.aplikasipos.data.repository.StoreProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class StoreProfileState {
    object Loading : StoreProfileState()
    data class Success(val profile: StoreProfile?) : StoreProfileState()
    data class Error(val message: String) : StoreProfileState()
}

class StoreProfileViewModel : ViewModel() {
    private val repository = StoreProfileRepository()

    private val _state = MutableStateFlow<StoreProfileState>(StoreProfileState.Loading)
    val state: StateFlow<StoreProfileState> = _state.asStateFlow()

    init {
        observe()
    }

    private fun observe() {
        viewModelScope.launch {
            try {
                repository.observeStoreProfile().collect { profile ->
                    _state.value = StoreProfileState.Success(profile)
                }
            } catch (e: Exception) {
                _state.value = StoreProfileState.Error(e.message ?: "Gagal memuat profil toko")
            }
        }
    }

    fun save(profile: StoreProfile, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = repository.upsertStoreProfile(profile)
            if (result.isSuccess) {
                onResult(true, "Profil toko berhasil disimpan")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Gagal menyimpan profil toko")
            }
        }
    }

    fun delete(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteStoreProfile()
            if (result.isSuccess) {
                onResult(true, "Profil toko berhasil dihapus")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Gagal menghapus profil toko")
            }
        }
    }
}
