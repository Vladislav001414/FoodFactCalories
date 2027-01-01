package com.example.foodfactcalories.presentation.util

import androidx.annotation.StringRes
import com.example.foodfactcalories.R
import retrofit2.HttpException
import java.io.IOException

enum class UiError(@StringRes val messageRes: Int, val isRetryable: Boolean = true) {
    NO_INTERNET(R.string.error_no_internet, isRetryable = true),
    API_LIMIT_REACHED(R.string.error_api_limit, isRetryable = false),
    SERVER_ERROR(R.string.error_server, isRetryable = true),
    NOT_FOUND(R.string.error_product_not_found, isRetryable = false),
    UNKNOWN(R.string.error_unknown, isRetryable = true)
}


fun Throwable.toUiError(): UiError = when (this) {
    is IOException -> UiError.NO_INTERNET
    is HttpException -> when (code()) {
        402, 429 -> UiError.API_LIMIT_REACHED
        in 500..599 -> UiError.SERVER_ERROR
        else -> UiError.UNKNOWN
    }
    else -> UiError.UNKNOWN
}
