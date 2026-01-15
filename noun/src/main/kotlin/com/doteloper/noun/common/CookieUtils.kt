package com.doteloper.noun.common

import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse

object CookieUtils {
    const val ACCESS_TOKEN_COOKIE = "ACCESS_TOKEN"
    const val REFRESH_TOKEN_COOKIE = "REFRESH_TOKEN"

    fun addTokenCookies(response: HttpServletResponse, accessToken: String, refreshToken: String) {
        val accessCookie = Cookie(ACCESS_TOKEN_COOKIE, accessToken).apply {
            isHttpOnly = true
            secure = false // 프로덕션에서는 true
            path = "/"
            maxAge = 60 * 60 // 1시간
        }

        val refreshCookie = Cookie(REFRESH_TOKEN_COOKIE, refreshToken).apply {
            isHttpOnly = true
            secure = false
            path = "/"
            maxAge = 60 * 60 * 24 * 7 // 7일
        }

        response.addCookie(accessCookie)
        response.addCookie(refreshCookie)
    }

    fun clearTokenCookies(response: HttpServletResponse) {
        listOf(ACCESS_TOKEN_COOKIE, REFRESH_TOKEN_COOKIE).forEach { name ->
            val cookie = Cookie(name, null).apply {
                maxAge = 0
                path = "/"
            }
            response.addCookie(cookie)
        }
    }

    fun getTokenFromCookie(request: HttpServletRequest, cookieName: String): String? {
        return request.cookies?.find { it.name == cookieName }?.value
    }
}

