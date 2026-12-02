package com.example.finalproject.page.auth.login

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject.R
import com.example.finalproject.data.repository.auth.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEvent(event: LoginUiEvent){
        when (event) {
            is LoginUiEvent.OnEmailChange -> {
                _uiState.update { it.copy(email = event.email, errorMessage = null) }
            }
            is LoginUiEvent.OnPasswordChanged -> {
                _uiState.update { it.copy(password = event.password, errorMessage = null) }
            }
            is LoginUiEvent.OnRememberLoginChanged -> {
                _uiState.update { it.copy(rememberLogin = event.checked) }
            }
            LoginUiEvent.OnLoginClick -> {
                performLogin()
            }
        }
    }

    private fun performLogin() {
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password
        val remember = _uiState.value.rememberLogin

        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.error_fill_all_fields)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.login(email, password, remember)

            result.onSuccess { session ->
                _uiState.update {
                    it.copy(
                        isLoading = false
                    )
                }
            }

            result.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: context.getString(R.string.error_invalid_credentials_or_network)
                    )
                }
            }
        }
    }
}