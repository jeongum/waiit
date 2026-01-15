package com.doteloper.noun.springconfig.filter

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import org.springframework.web.util.ContentCachingRequestWrapper
import org.springframework.web.util.ContentCachingResponseWrapper
import java.nio.charset.StandardCharsets

@Component
class LoggingFilter : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(LoggingFilter::class.java)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val cachedRequest = ContentCachingRequestWrapper(request)
        val cachedResponse = ContentCachingResponseWrapper(response)

        val startTime = System.currentTimeMillis()

        try {
            filterChain.doFilter(cachedRequest, cachedResponse)
        } finally {
            val duration = System.currentTimeMillis() - startTime
            // swagger 관련 요청은 로그를 남기지 않음
            if (!isSwaggerRequest(cachedRequest)) {
                logRequest(cachedRequest)
                logResponse(cachedResponse, duration)
            }
            cachedResponse.copyBodyToResponse()
        }
    }

    private fun isSwaggerRequest(request: HttpServletRequest): Boolean {
        val uri = request.requestURI
        return uri.startsWith("/swagger") ||
            uri.startsWith("/v3/api-docs") ||
            uri.startsWith("/swagger-ui") ||
            uri.startsWith("/api-docs")
    }

    private fun logRequest(request: ContentCachingRequestWrapper) {
        val uri = request.requestURI
        val queryString = request.queryString?.let { "?$it" } ?: ""
        val method = request.method
        val body = getRequestBody(request)

        log.info("==> REQUEST: {} {}{}", method, uri, queryString)
        if (body.isNotBlank()) {
            log.info("==> REQUEST BODY: {}", body)
        }
    }

    private fun logResponse(response: ContentCachingResponseWrapper, duration: Long) {
        val status = response.status
        val body = getResponseBody(response)

        log.info("<== RESPONSE: {} ({}ms)", status, duration)
        if (body.isNotBlank() && body.length <= 1000) {
            log.info("<== RESPONSE BODY: {}", body)
        } else if (body.length > 1000) {
            log.info("<== RESPONSE BODY: {}... (truncated, total {} chars)", body.take(1000), body.length)
        }
    }

    private fun getRequestBody(request: ContentCachingRequestWrapper): String {
        return try {
            String(request.contentAsByteArray, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            ""
        }
    }

    private fun getResponseBody(response: ContentCachingResponseWrapper): String {
        return try {
            String(response.contentAsByteArray, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            ""
        }
    }
}
