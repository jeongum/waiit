package com.gipi.noun.exception

import com.doteloper.noun.exception.ErrorCode
import java.lang.Exception

data class CustomException(
    val errorCode: ErrorCode
) : Exception(errorCode.message) {
    companion object {
        fun buildCustomException(ex: Exception): CustomException =
            when(ex) {
                is CustomException -> ex
                else -> CustomException(ErrorCode.UNKNOWN_ERROR)
            }
    }
}
