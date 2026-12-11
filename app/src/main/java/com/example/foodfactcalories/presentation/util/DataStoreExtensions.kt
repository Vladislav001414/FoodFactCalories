package com.example.foodfactcalories.presentation.util

import androidx.annotation.StringRes
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.IOException
import com.example.foodfactcalories.R

@StringRes
fun Throwable.toProfileErrorResId(): Int {
    return when (this) {
        is CorruptionException -> R.string.error_storage_corrupted
        is IOException -> R.string.error_storage_io
        is ClassCastException -> R.string.error_storage_type_mismatch
        else -> R.string.error_unknown
    }
}