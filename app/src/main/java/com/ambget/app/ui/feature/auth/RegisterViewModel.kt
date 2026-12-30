package com.ambget.app.ui.feature.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.local.entity.UserEntity
import com.ambget.app.data.security.PasswordHasher
import com.ambget.app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class RegisterViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _isRegisterSuccess = MutableSharedFlow<String>()
    val isRegisterSuccess: SharedFlow<String> = _isRegisterSuccess.asSharedFlow()

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, errorMessage = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun onPhoneChange(phone: String) {
        _uiState.update { it.copy(phone = phone, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun register() {
        val name = _uiState.value.name.trim()
        val email = _uiState.value.email.trim()
        val phone = _uiState.value.phone.trim()
        val password = _uiState.value.password
        val confirmPassword = _uiState.value.confirmPassword

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Semua kolom wajib diisi") }
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }

        if (password.length < 8) {
            _uiState.update { it.copy(errorMessage = "Kata sandi minimal 8 karakter") }
            return
        }

        if (password != confirmPassword) {
            _uiState.update { it.copy(errorMessage = "Konfirmasi kata sandi tidak cocok") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val normalizedEmail = email.lowercase()
            val existingUser = userRepository.findUserByEmail(normalizedEmail)
            if (existingUser != null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Email sudah terdaftar")
                }
                return@launch
            }

            val hashResult = PasswordHasher.hashPassword(password)

            val newUser = UserEntity(
                name = name,
                email = normalizedEmail,
                phone = phone,
                passwordHash = hashResult.hash,
                passwordSalt = hashResult.salt,
                createdAt = System.currentTimeMillis()
            )

            userRepository.insertUser(newUser)

            _uiState.update { it.copy(isLoading = false) }
            _isRegisterSuccess.emit("Registrasi berhasil, silakan masuk")
        }
    }
}
