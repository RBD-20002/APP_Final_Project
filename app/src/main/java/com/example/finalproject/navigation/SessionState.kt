package com.example.finalproject.navigation

import com.example.finalproject.model.UserSession

sealed interface SessionState {
    data object Loading: SessionState
    data object LoggedOut: SessionState
    data class LoggedIn(val user: UserSession): SessionState
}