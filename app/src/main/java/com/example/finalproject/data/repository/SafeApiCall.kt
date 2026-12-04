package com.example.finalproject.data.repository

import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

fun extractApiErrorMessage(rawBody: String?, defaultErrorMessage: String): String {
    if (rawBody.isNullOrBlank()) return defaultErrorMessage
    return try {
        val json = JSONObject(rawBody)
        json.optString("message").takeIf { it.isNotBlank() } ?: rawBody
    } catch (e: Exception) {
        rawBody
    }
}

suspend inline fun <T> safeApiCall(
    defaultErrorMessage: String = "Error en la petición",
    crossinline apiCall: suspend () -> Response<T>
): Result<T> {
    return try {
        val response = apiCall()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body)
        } else {
            val rawError = response.errorBody()?.string()
            val errorMsg = extractApiErrorMessage(rawError, defaultErrorMessage)
            Result.failure(Exception(errorMsg))
        }
    } catch (e: IOException) {
        Result.failure(Exception("Error de red"))
    } catch (e: Exception) {
        Result.failure(e)
    }
}

suspend inline fun safeUnitApiCall(
    defaultErrorMessage: String = "Error en la petición",
    crossinline apiCall: suspend () -> Response<Unit>
): Result<Unit> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            val rawError = response.errorBody()?.string()
            val errorMsg = extractApiErrorMessage(rawError, defaultErrorMessage)
            Result.failure(Exception(errorMsg))
        }
    } catch (e: IOException) {
        Result.failure(Exception("Error de red"))
    } catch (e: Exception) {
        Result.failure(e)
    }
}