package com.example.aplikasipos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasipos.data.model.User
import com.example.aplikasipos.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Initial : AuthState()
    object Loading : AuthState()
    data class Success(val user: User?) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Initial)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    init {
        checkAuthState()
    }
    
    private fun checkAuthState() {
        viewModelScope.launch {
            if (repository.isUserLoggedIn) {
                repository.getCurrentUserFlow().collect { user ->
                    _currentUser.value = user
                    _authState.value = AuthState.Success(user)
                }
            } else {
                _authState.value = AuthState.Initial
            }
        }
    }
    
    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            val result = repository.signIn(email, password)
            
            if (result.isSuccess) {
                val userResult = repository.getCurrentUserData()
                if (userResult.isSuccess) {
                    _currentUser.value = userResult.getOrNull()
                    _authState.value = AuthState.Success(userResult.getOrNull())
                } else {
                    _authState.value = AuthState.Error("Failed to load user data")
                }
            } else {
                _authState.value = AuthState.Error(
                    result.exceptionOrNull()?.message ?: "Sign in failed"
                )
            }
        }
    }
    
    fun signUp(email: String, password: String, name: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            val result = repository.signUp(email, password, name)
            
            if (result.isSuccess) {
                val userResult = repository.getCurrentUserData()
                if (userResult.isSuccess) {
                    _currentUser.value = userResult.getOrNull()
                    _authState.value = AuthState.Success(userResult.getOrNull())
                } else {
                    _authState.value = AuthState.Error("Failed to load user data")
                }
            } else {
                _authState.value = AuthState.Error(
                    result.exceptionOrNull()?.message ?: "Sign up failed"
                )
            }
        }
    }
    
    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _currentUser.value = null
            _authState.value = AuthState.Initial
        }
    }
    
    fun resetPassword(email: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = repository.resetPassword(email)
            if (result.isSuccess) {
                onResult(true, "Password reset email sent")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Failed to send reset email")
            }
        }
    }
}

