package com.ambget.app.ui.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.security.PasswordHasher
import com.ambget.app.data.repository.UserRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class LoginViewModel(
    private val sessionManager: SessionManager,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _isLoginSuccess = MutableSharedFlow<Boolean>()
    val isLoginSuccess: SharedFlow<Boolean> = _isLoginSuccess.asSharedFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun setSuccessMessage(message: String) {
        _uiState.update { it.copy(successMessage = message) }
    }

    fun login() {
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password

        if (email.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email dan kata sandi wajib diisi") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val normalizedEmail = email.lowercase()
            val user = userRepository.findUserByEmail(normalizedEmail)

            if (user == null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Email atau kata sandi salah")
                }
                return@launch
            }

            val isPasswordValid = PasswordHasher.verifyPassword(
                password = password,
                hash = user.passwordHash,
                salt = user.passwordSalt
            )

            if (!isPasswordValid) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Email atau kata sandi salah")
                }
                return@launch
            }

            sessionManager.saveUserId(user.id)
            _uiState.update { it.copy(isLoading = false) }
            _isLoginSuccess.emit(true)
        }
    }
}
