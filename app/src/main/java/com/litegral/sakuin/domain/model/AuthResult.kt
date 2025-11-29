package com.litegral.sakuin.domain.model

sealed class AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>()
    data class Error(val exception: Exception) : AuthResult<Nothing>()
    data object Loading : AuthResult<Nothing>()
}

// Extension functions for easier handling
inline fun <T> AuthResult<T>.onSuccess(action: (T) -> Unit): AuthResult<T> {
    if (this is AuthResult.Success) {
        action(data)
    }
    return this
}

inline fun <T> AuthResult<T>.onError(action: (Exception) -> Unit): AuthResult<T> {
    if (this is AuthResult.Error) {
        action(exception)
    }
    return this
}

inline fun <T> AuthResult<T>.onLoading(action: () -> Unit): AuthResult<T> {
    if (this is AuthResult.Loading) {
        action()
    }
    return this
}
