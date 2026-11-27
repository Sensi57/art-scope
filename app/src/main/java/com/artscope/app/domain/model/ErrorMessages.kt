package com.artscope.app.domain.model

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Converts any failure into a short message that can be shown to the user. */
fun Throwable.toUserMessage(): String = when (this) {
    is UnknownHostException, is ConnectException ->
        "No internet connection. Check your network and try again."
    is SocketTimeoutException ->
        "The server took too long to respond."
    is HttpException -> when (val code = code()) {
        403 -> "The collection refused this request (code 403)."
        in 500..599 -> "The museum's server is having trouble (code $code)."
        else -> "Server error (code $code)."
    }
    is SerializationException -> "Received unexpected data from the server."
    is IOException -> "Network error. Please try again."
    else -> "Something went wrong. Please try again."
}
