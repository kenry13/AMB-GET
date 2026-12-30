package com.ambget.app.ui.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.repository.UserRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

sealed interface SplashDestination {
    object Home : SplashDestination
    object Login : SplashDestination
}

class SplashViewModel(
    private val sessionManager: SessionManager,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _destination = MutableSharedFlow<SplashDestination>()
    val destination: SharedFlow<SplashDestination> = _destination.asSharedFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            val userId = sessionManager.userId.firstOrNull()

            var isValidUser = false
            if (userId != null && userId > 0) {
                val user = userRepository.findUserById(userId)
                isValidUser = (user != null)
            }

            val elapsedTime = System.currentTimeMillis() - startTime
            val remainingTime = 1200L - elapsedTime
            if (remainingTime > 0) {
                delay(remainingTime)
            }

            if (isValidUser) {
                _destination.emit(SplashDestination.Home)
            } else {
                if (userId != null && userId > 0 && !isValidUser) {
                    sessionManager.clearSession()
                }
                _destination.emit(SplashDestination.Login)
            }
        }
    }
}
