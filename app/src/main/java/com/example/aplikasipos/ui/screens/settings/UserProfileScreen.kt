package com.example.aplikasipos.ui.screens.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.aplikasipos.ui.components.ErrorDialog
import com.example.aplikasipos.ui.components.SuccessDialog
import com.example.aplikasipos.ui.viewmodel.UserProfileState
import com.example.aplikasipos.ui.viewmodel.UserProfileViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
	onBack: () -> Unit,
	viewModel: UserProfileViewModel = viewModel()
) {
	val state by viewModel.state.collectAsState()
	val user = (state as? UserProfileState.Success)?.user

	val context = LocalContext.current
	val scope = rememberCoroutineScope()

	var name by remember { mutableStateOf("") }
	var currentPassword by remember { mutableStateOf("") }
	var newPassword by remember { mutableStateOf("") }

	var showSuccess by remember { mutableStateOf(false) }
	var successMessage by remember { mutableStateOf("") }

	var showError by remember { mutableStateOf(false) }
	var errorMessage by remember { mutableStateOf("") }

	var hydrated by remember { mutableStateOf(false) }

	LaunchedEffect(user?.id) {
		if (!hydrated) {
			name = user?.name.orEmpty()
			hydrated = true
		}
	}

	val imagePickerLauncher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.PickVisualMedia(),
		onResult = { uri: Uri? ->
			if (uri != null) {
				scope.launch {
					try {
						val inputStream = context.contentResolver.openInputStream(uri)
						if (inputStream == null) {
							errorMessage = "Gagal membuka file gambar"
							showError = true
							return@launch
						}

						val dir = File(context.filesDir, "profile_images").apply { mkdirs() }
						val uidHint = user?.id?.takeIf { it.isNotBlank() } ?: "user"
						val file = File(dir, "${uidHint}_${System.currentTimeMillis()}.jpg")
						inputStream.use { input ->
							file.outputStream().use { output ->
								input.copyTo(output)
							}
						}

						val localUri = file.toUri().toString()
						viewModel.updatePhotoLocal(localUri) { success, message ->
							if (success) {
								successMessage = message
								showSuccess = true
							} else {
								errorMessage = message
								showError = true
							}
						}
					} catch (e: Exception) {
						errorMessage = e.message ?: "Gagal menyimpan foto"
						showError = true
					}
				}
			}
		}
	)

	if (showSuccess) {
		SuccessDialog(
			message = successMessage,
			onDismiss = { showSuccess = false }
		)
	}

	if (showError) {
		ErrorDialog(
			message = errorMessage,
			onDismiss = { showError = false }
		)
	}

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text("Profil Pengguna") },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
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
			verticalArrangement = Arrangement.spacedBy(12.dp)
		) {
			Card(
				modifier = Modifier.fillMaxWidth(),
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
					Row(
						modifier = Modifier.fillMaxWidth(),
						verticalAlignment = Alignment.CenterVertically
					) {
						val photoUrl = user?.photoUrl.orEmpty()
						Box(
							modifier = Modifier
								.size(72.dp)
								.clip(RoundedCornerShape(18.dp)),
							contentAlignment = Alignment.Center
						) {
							if (photoUrl.isNotBlank()) {
								AsyncImage(
									model = photoUrl,
									contentDescription = "Foto Profil",
									modifier = Modifier.fillMaxSize(),
									contentScale = ContentScale.Crop
								)
							} else {
								Icon(
									imageVector = Icons.Default.Person,
									contentDescription = null,
									modifier = Modifier.size(40.dp),
									tint = MaterialTheme.colorScheme.primary
								)
							}
						}

						Spacer(modifier = Modifier.size(12.dp))

						Column(modifier = Modifier.weight(1f)) {
							Text(
								text = user?.email ?: "-",
								style = MaterialTheme.typography.bodyMedium,
								color = MaterialTheme.colorScheme.onSurface
							)
							Spacer(modifier = Modifier.height(4.dp))
							Text(
								text = "Role: ${user?.role?.name ?: "-"}",
								style = MaterialTheme.typography.bodySmall,
								color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
							)
						}

						OutlinedButton(
							onClick = {
								imagePickerLauncher.launch(
									PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
								)
							}
						) {
							Icon(Icons.Default.CameraAlt, contentDescription = null)
							Spacer(modifier = Modifier.size(8.dp))
							Text("Ganti")
						}
					}
				}
			}

			Card(
				modifier = Modifier.fillMaxWidth(),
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
					Text(
						text = "Username",
						style = MaterialTheme.typography.titleMedium,
						color = MaterialTheme.colorScheme.onSurface
					)

					OutlinedTextField(
						value = name,
						onValueChange = { name = it },
						label = { Text("Nama") },
						modifier = Modifier.fillMaxWidth(),
						singleLine = true
					)

					TextButton(
						onClick = {
							viewModel.updateName(name) { success, message ->
								if (success) {
									successMessage = message
									showSuccess = true
								} else {
									errorMessage = message
									showError = true
								}
							}
						},
						modifier = Modifier.align(Alignment.End)
					) {
						Icon(Icons.Default.Save, contentDescription = null)
						Spacer(modifier = Modifier.size(8.dp))
						Text("Simpan")
					}
				}
			}

			Card(
				modifier = Modifier.fillMaxWidth(),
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
					Text(
						text = "Ganti Kata Sandi",
						style = MaterialTheme.typography.titleMedium,
						color = MaterialTheme.colorScheme.onSurface
					)

					OutlinedTextField(
						value = currentPassword,
						onValueChange = { currentPassword = it },
						label = { Text("Password saat ini") },
						modifier = Modifier.fillMaxWidth(),
						singleLine = true,
						visualTransformation = PasswordVisualTransformation()
					)

					OutlinedTextField(
						value = newPassword,
						onValueChange = { newPassword = it },
						label = { Text("Password baru") },
						modifier = Modifier.fillMaxWidth(),
						singleLine = true,
						visualTransformation = PasswordVisualTransformation()
					)

					TextButton(
						onClick = {
							viewModel.changePassword(currentPassword, newPassword) { success, message ->
								if (success) {
									currentPassword = ""
									newPassword = ""
									successMessage = message
									showSuccess = true
								} else {
									errorMessage = message
									showError = true
								}
							}
						},
						modifier = Modifier.align(Alignment.End)
					) {
						Icon(Icons.Default.Security, contentDescription = null)
						Spacer(modifier = Modifier.size(8.dp))
						Text("Ganti")
					}
				}
			}
		}
	}
}

