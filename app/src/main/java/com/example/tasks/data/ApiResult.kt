package com.example.tasks.data

sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
    data class Cached<out T>(val data: T, val isFromCache: Boolean = true) : Result<T>()
}