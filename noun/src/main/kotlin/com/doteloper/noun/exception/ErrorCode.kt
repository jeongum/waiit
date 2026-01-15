package com.doteloper.noun.exception

import org.springframework.http.HttpStatus

data class ErrorCode(
    val httpStatus: HttpStatus, val errorCode: Int, val message: String
) {
    companion object {
        val INVALID_JWT_SIGNATURE = ErrorCode(HttpStatus.UNAUTHORIZED, 1, "Invalid JWT Signature")
        val INVALID_JWT_TOKEN = ErrorCode(HttpStatus.UNAUTHORIZED, 2, "Invalid JWT Token")
        val EXPIRED_JWT_TOKEN = ErrorCode(HttpStatus.UNAUTHORIZED, 3, "Expired JWT Token")

        val AUTHENTICATION_FAIL = ErrorCode(HttpStatus.UNAUTHORIZED, 10001, "Invalid Login Info")
        val ALREADY_EXIST_USER = ErrorCode(HttpStatus.BAD_REQUEST, 10002, "Already Exists User")
        val NOT_FOUND_USER = ErrorCode(HttpStatus.NOT_FOUND, 10003, "NOT REGISTERED USER")
        val NOT_FOUND_SOCIAL_MEMBER = ErrorCode(HttpStatus.NOT_FOUND, 10021, "Not Found Social Membere")
        val INVALID_SOCIAL_TYPE = ErrorCode(HttpStatus.BAD_REQUEST, 10022, "Invalid Social Type")
        val NO_MEMBER_ID = ErrorCode(HttpStatus.BAD_REQUEST, 10004, "MEMBER ID NOT EXIST")
        val NOT_ALLOWED_TYPE = ErrorCode(HttpStatus.BAD_REQUEST, 10011, "Not Allowed Member Type")

        val NO_HISTORY_ID = ErrorCode(HttpStatus.BAD_REQUEST, 20001, "HISTORY ID NOT EXIST")
        val ALREADY_EXCEED_COUNT = ErrorCode(HttpStatus.BAD_REQUEST, 20011, "ALREADY EXCEED COUNT")

        val NOT_FOUND_GROUP_INFO = ErrorCode(HttpStatus.NOT_FOUND, 30000, "NOT FOUND GROUP")

        val DETERMINER_SERVER_ERROR = ErrorCode(HttpStatus.BAD_REQUEST, 50001, "DETERMINER SERVER ERROR")
        val KAPI_SERVER_ERROR = ErrorCode(HttpStatus.BAD_REQUEST, 50002, "KAPI SERVER ERROR")
        val NAVER_SERVER_ERROR = ErrorCode(HttpStatus.BAD_REQUEST, 50003, "NAVER SERVER ERROR")
        val FCM_SERVER_ERROR = ErrorCode(HttpStatus.BAD_REQUEST, 50004, "FCM SERVER ERROR")

        val UNKNOWN_ERROR = ErrorCode(HttpStatus.INTERNAL_SERVER_ERROR, 99999, "Internal Server Error")
    }
}

