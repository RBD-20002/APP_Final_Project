package com.example.finalproject.data.repository

import retrofit2.Response
import java.io.IOException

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
            val errorMsg = response.errorBody()?.string()?.takeIf { it.isNotBlank() } ?: defaultErrorMessage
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
            val errorMsg = response.errorBody()?.string()?.takeIf { it.isNotBlank() } ?: defaultErrorMessage
            Result.failure(Exception(errorMsg))
        }
    } catch (e: IOException) {
        Result.failure(Exception("Error de red"))
    } catch (e: Exception) {
        Result.failure(e)
    }
}