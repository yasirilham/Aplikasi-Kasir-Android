package com.example.aplikasipos.ui.viewmodel

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasipos.data.repository.BackupRestoreRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class BackupRestoreState {
    object Idle : BackupRestoreState()
    object Loading : BackupRestoreState()
    data class Success(val message: String) : BackupRestoreState()
    data class Error(val message: String) : BackupRestoreState()
}

class BackupRestoreViewModel : ViewModel() {
    private val repository = BackupRestoreRepository()

    private val _state = MutableStateFlow<BackupRestoreState>(BackupRestoreState.Idle)
    val state: StateFlow<BackupRestoreState> = _state.asStateFlow()

    fun resetState() {
        _state.value = BackupRestoreState.Idle
    }

    fun backupToUri(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            _state.value = BackupRestoreState.Loading

            val exportResult = repository.exportToJson()
            if (exportResult.isFailure) {
                _state.value = BackupRestoreState.Error(exportResult.exceptionOrNull()?.message ?: "Gagal membuat backup")
                return@launch
            }

            val json = exportResult.getOrNull().orEmpty()

            val writeOk = withContext(Dispatchers.IO) {
                try {
                    contentResolver.openOutputStream(uri)?.use { output ->
                        output.write(json.toByteArray(Charsets.UTF_8))
                        output.flush()
                    } ?: return@withContext false
                    true
                } catch (_: Exception) {
                    false
                }
            }

            if (writeOk) {
                _state.value = BackupRestoreState.Success("Backup berhasil disimpan")
            } else {
                _state.value = BackupRestoreState.Error("Gagal menyimpan file backup")
            }
        }
    }

    fun restoreFromUri(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            _state.value = BackupRestoreState.Loading

            val json = withContext(Dispatchers.IO) {
                try {
                    contentResolver.openInputStream(uri)?.use { input ->
                        input.readBytes().toString(Charsets.UTF_8)
                    }
                } catch (_: Exception) {
                    null
                }
            }

            if (json.isNullOrBlank()) {
                _state.value = BackupRestoreState.Error("File backup tidak valid atau kosong")
                return@launch
            }

            val restoreResult = repository.restoreFromJson(json)
            if (restoreResult.isSuccess) {
                _state.value = BackupRestoreState.Success("Restore berhasil")
            } else {
                _state.value = BackupRestoreState.Error(restoreResult.exceptionOrNull()?.message ?: "Gagal restore")
            }
        }
    }
}
