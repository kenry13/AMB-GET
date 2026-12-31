package com.ambget.app.ui.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.local.entity.UserEntity
import com.ambget.app.data.repository.UserRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = true,
    val user: UserEntity? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel(
    private val sessionManager: SessionManager,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _isLoggedOut = MutableSharedFlow<Boolean>()
    val isLoggedOut: SharedFlow<Boolean> = _isLoggedOut.asSharedFlow()

    init {
        loadUser()
    }

    fun loadUser() {
        viewModelScope.launch {
            _uiState.value = ProfileUiState(isLoading = true)
            sessionManager.userId
                .flatMapLatest { userId ->
                    if (userId != null) {
                        userRepository.getUserById(userId)
                    } else {
                        flowOf(null)
                    }
                }
                .catch { e ->
                    _uiState.value = ProfileUiState(
                        isLoading = false,
                        user = null,
                        errorMessage = e.message ?: "Gagal memuat data profil"
                    )
                }
                .collect { userEntity ->
                    if (userEntity != null) {
                        _uiState.value = ProfileUiState(
                            isLoading = false,
                            user = userEntity,
                            errorMessage = null
                        )
                    } else {
                        _uiState.value = ProfileUiState(
                            isLoading = false,
                            user = null,
                            errorMessage = "Data profil tidak ditemukan"
                        )
                    }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
            _isLoggedOut.emit(true)
        }
    }
}
