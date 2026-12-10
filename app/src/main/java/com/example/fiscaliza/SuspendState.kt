package com.example.fiscaliza

import retrofit2.HttpException
import java.io.IOException

sealed class SuspendState<out SuccessDataType> {
    data object Loading : SuspendState<Nothing>()
    data object Empty : SuspendState<Nothing>()
    data class Error(val errorMessage: String) : SuspendState<Nothing>()
    data class Success<out T>(val data: T) : SuspendState<T>()
}

fun Throwable.toMensagem(): String = when (this) {
    is IOException -> "Sem conexão com a internet. Verifique sua rede."
    is HttpException -> "A Câmara não respondeu (erro ${code()}). Tente de novo."
    else -> "Não foi possível carregar os dados."
}