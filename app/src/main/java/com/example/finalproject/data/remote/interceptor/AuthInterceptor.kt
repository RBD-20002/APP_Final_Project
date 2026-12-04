package com.example.finalproject.data.remote.interceptor

import com.example.finalproject.data.local.datastore.SessionDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionDataStore: SessionDataStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = sessionDataStore.getCachedToken() ?: runBlocking {
            sessionDataStore.getToken()
        }

        val requestBuilder = request.newBuilder()

        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())

        val path = request.url.encodedPath
        val isPublicAuthEndpoint = path.endsWith("/users/login") || path.endsWith("/users")

        if (response.code == 401 && !isPublicAuthEndpoint) {
            runBlocking {
                sessionDataStore.clearSession()
            }
        }

        return response
    }
}