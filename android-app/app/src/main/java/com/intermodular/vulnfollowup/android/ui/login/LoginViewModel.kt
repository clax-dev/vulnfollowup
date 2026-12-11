package com.intermodular.vulnfollowup.android.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intermodular.vulnfollowup.android.data.VulnerabilityRepository
import kotlinx.coroutines.launch

data class LoginState(
    val username: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false
)

class LoginViewModel(private val repository: VulnerabilityRepository) : ViewModel() {

    var state by mutableStateOf(LoginState())
        private set

    fun onUsernameChange(value: String) {
        state = state.copy(username = value, error = null)
    }

    fun onPasswordChange(value: String) {
        state = state.copy(password = value, error = null)
    }

    fun login() {
        // Validación mínima en el cliente; la de verdad la hace el backend (400/401)
        if (state.username.isBlank() || state.password.isBlank()) {
            state = state.copy(error = "Escribe el usuario y la contraseña")
            return
        }
        state = state.copy(loading = true, error = null)
        viewModelScope.launch {
            repository.login(state.username, state.password)
                .onSuccess { state = state.copy(loading = false, loggedIn = true, password = "") }
                .onFailure { state = state.copy(loading = false, error = it.message) }
        }
    }
}
