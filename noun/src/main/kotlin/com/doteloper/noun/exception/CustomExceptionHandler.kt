package com.doteloper.noun.exception

import com.doteloper.noun.common.BaseResponse
import com.doteloper.noun.common.Const
import com.doteloper.noun.common.Const.Logging.IGNORE_PATTERN
import com.doteloper.noun.common.ResultCode
import com.gipi.noun.exception.CustomException
import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.MalformedJwtException
import io.jsonwebtoken.security.SignatureException
import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class CustomExceptionHandler {
    private val applicationLogger = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(JwtException::class)
    fun handleSignatureException(request: HttpServletRequest, ex: JwtException): ResponseEntity<BaseResponse<Int>> {
        val errorCode = when (ex) {
            is SignatureException -> ErrorCode.INVALID_JWT_SIGNATURE
            is MalformedJwtException -> ErrorCode.INVALID_JWT_TOKEN
            is ExpiredJwtException -> ErrorCode.EXPIRED_JWT_TOKEN
            else -> ErrorCode.UNKNOWN_ERROR
        }

        return ResponseEntity(
            BaseResponse(
                resultCode = ResultCode.ERROR.name, errorCode = errorCode
            ), errorCode.httpStatus
        )
    }

    @ExceptionHandler(BadCredentialsException::class)
    fun handleBadCredentialException(e: BadCredentialsException): ResponseEntity<BaseResponse<Int>> = ResponseEntity(
        BaseResponse(
            resultCode = ResultCode.ERROR.name, errorCode = ErrorCode.AUTHENTICATION_FAIL
        ), ErrorCode.AUTHENTICATION_FAIL.httpStatus
    )

    @ExceptionHandler(Exception::class, CustomException::class)
    protected fun handleException(request: HttpServletRequest, ex: Exception): ResponseEntity<BaseResponse<Int>> {
        if (CustomException.buildCustomException(ex).errorCode.httpStatus != HttpStatus.UNAUTHORIZED) {
            logException(request, ex)
        }

        return CustomException.buildCustomException(ex).run {
            ResponseEntity(
                BaseResponse(
                    resultCode = ResultCode.ERROR.name, errorCode = errorCode
                ), errorCode.httpStatus
            )
        }
    }

    private fun logException(request: HttpServletRequest, ex: Exception) {
        if (IGNORE_PATTERN.none { request.requestURI.contains(it) }) return
        val exceptionData = """
            |
            |[EXCEPTION] ${ex.javaClass}
            |MESSAGE >> ${ex.message}
            |
        """.trimMargin()
        applicationLogger.error(exceptionData, ex)
        request.setAttribute(Const.HeaderKeys.EXCEPTION, ex)
    }
}
