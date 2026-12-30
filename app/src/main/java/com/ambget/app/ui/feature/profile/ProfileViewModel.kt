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
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel(
    private val sessionManager: SessionManager,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _user = MutableStateFlow<UserEntity?>(null)
    val user: StateFlow<UserEntity?> = _user.asStateFlow()

    private val _isLoggedOut = MutableSharedFlow<Boolean>()
    val isLoggedOut: SharedFlow<Boolean> = _isLoggedOut.asSharedFlow()

    init {
        sessionManager.userId
            .filterNotNull()
            .flatMapLatest { userId ->
                userRepository.getUserById(userId)
            }
            .onEach { userEntity ->
                _user.value = userEntity
            }
            .launchIn(viewModelScope)
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
            _isLoggedOut.emit(true)
        }
    }
}
