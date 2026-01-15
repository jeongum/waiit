package com.doteloper.noun.springconfig.security

import com.doteloper.noun.exception.ErrorCode
import com.gipi.noun.exception.CustomException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerExceptionResolver

@Component
class JwtAuthenticationEntryPoint(
    @Qualifier("handlerExceptionResolver")
    private val resolver: HandlerExceptionResolver
) : AuthenticationEntryPoint {
    override fun commence(
        request: HttpServletRequest?, response: HttpServletResponse?, authException: AuthenticationException?
    ) {
        val exception = (request!!.getAttribute("exception") as? Exception) ?: CustomException(ErrorCode.AUTHENTICATION_FAIL)
        resolver.resolveException(request!!, response!!, null, exception)
    }
}
