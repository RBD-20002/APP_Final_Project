package com.example.finalproject.data.remote.interceptor

import okhttp3.logging.HttpLoggingInterceptor

object NetworkLoggingInterceptor {

    fun create(enabled: Boolean = true): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (enabled) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }
}