package com.example.finalproject.data.repository.auth

import com.example.finalproject.data.local.datastore.SessionDataStore
import com.example.finalproject.data.remote.api.AuthApiService
import com.example.finalproject.data.remote.dto.auth.UserCreateDTO
import com.example.finalproject.data.remote.dto.auth.UserLoginDTO
import com.example.finalproject.data.repository.safeApiCall
import com.example.finalproject.model.UserSession
import kotlinx.coroutines.flow.Flow

class AuthRepositoryImpl(
    private val authApiService: AuthApiService,
    private val sessionDataStore: SessionDataStore
) : AuthRepository {
    override val currentSession: Flow<UserSession?> = sessionDataStore.userSession

    override suspend fun login(email: String, password: String, remember: Boolean): Result<UserSession> {
        return safeApiCall("Error en el login") {
            authApiService.login(UserLoginDTO(email, password))
        }.mapCatching { dto ->
            val userSession = UserSession(
                idUser = dto.idUser,
                userName = dto.userName,
                userEmail = dto.userEmail,
                token = dto.token
            )
            sessionDataStore.saveSession(userSession, remember = remember)
            userSession
        }
    }

    override suspend fun register(name: String, email: String, password: String): Result<UserSession> {
        return safeApiCall("Error en el registro") {
            authApiService.register(UserCreateDTO(userName = name, userEmail = email, userPassword = password))
        }.mapCatching { dto ->
            val userSession = UserSession(
                idUser = dto.idUser,
                userName = dto.userName,
                userEmail = dto.userEmail,
                token = dto.token
            )
            sessionDataStore.saveSession(userSession)
            userSession
        }
    }

    override suspend fun logout() {
        sessionDataStore.clearSession()
    }
}