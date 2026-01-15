package com.doteloper.noun.common

import com.doteloper.noun.exception.ErrorCode

data class BaseResponse<T>(
    val resultCode: String = ResultCode.SUCCESS.name,
    val data: T? = null,
    val errorCode: ErrorCode? = null
)
