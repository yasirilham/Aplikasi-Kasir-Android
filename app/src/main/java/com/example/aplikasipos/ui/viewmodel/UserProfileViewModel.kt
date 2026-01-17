package com.example.aplikasipos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasipos.data.model.User
import com.example.aplikasipos.data.repository.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UserProfileState {
    object Loading : UserProfileState()
    data class Success(val user: User?) : UserProfileState()
    data class Error(val message: String) : UserProfileState()
}

class UserProfileViewModel : ViewModel() {
    private val repository = UserProfileRepository()

    private val _state = MutableStateFlow<UserProfileState>(UserProfileState.Loading)
    val state: StateFlow<UserProfileState> = _state.asStateFlow()

    init {
        observe()
    }

    private fun observe() {
        viewModelScope.launch {
            try {
                repository.observeCurrentUser().collect { user ->
                    _state.value = UserProfileState.Success(user)
                }
            } catch (e: Exception) {
                _state.value = UserProfileState.Error(e.message ?: "Gagal memuat profil pengguna")
            }
        }
    }

    fun updateName(name: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val trimmed = name.trim()
            if (trimmed.isBlank()) {
                onResult(false, "Username tidak boleh kosong")
                return@launch
            }
            val result = repository.updateUserName(trimmed)
            if (result.isSuccess) {
                onResult(true, "Username berhasil diperbarui")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Gagal memperbarui username")
            }
        }
    }

    fun updatePhotoLocal(localPhotoUri: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val trimmed = localPhotoUri.trim()
            if (trimmed.isBlank()) {
                onResult(false, "Gambar tidak valid")
                return@launch
            }

            val result = repository.setProfilePhotoUrl(trimmed)
            if (result.isSuccess) {
                onResult(true, "Foto profil berhasil diperbarui")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Gagal memperbarui foto profil")
            }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            if (currentPassword.isBlank()) {
                onResult(false, "Password saat ini wajib diisi")
                return@launch
            }
            if (newPassword.length < 6) {
                onResult(false, "Password baru minimal 6 karakter")
                return@launch
            }

            val result = repository.changePassword(currentPassword, newPassword)
            if (result.isSuccess) {
                onResult(true, "Password berhasil diganti")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Gagal mengganti password")
            }
        }
    }
}
