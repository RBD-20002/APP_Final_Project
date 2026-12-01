package com.example.finalproject.page.auth.login

data class LoginUiState (
    val email: String = "",
    val password: String = "",
    val rememberLogin: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)