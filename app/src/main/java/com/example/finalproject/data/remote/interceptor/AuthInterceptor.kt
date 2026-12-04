package com.example.finalproject.data.remote.interceptor

import com.example.finalproject.data.local.datastore.SessionDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionDataStore: SessionDataStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = sessionDataStore.getCachedToken() ?: runBlocking {
            sessionDataStore.getToken()
        }

        val requestBuilder = originalRequest.newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())
        val path = originalRequest.url.encodedPath
        val isAuthEndpoint = path.endsWith("/users/login") || path.endsWith("/users")

        if (response.code == 401 && !isAuthEndpoint) {
            runBlocking {
                sessionDataStore.clearSession()
            }
        }

        return response
    }
}