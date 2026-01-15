package com.doteloper.noun.springconfig.security

import com.doteloper.noun.common.Const
import com.doteloper.noun.common.Const.Header.ACCESS_TOKEN
import com.doteloper.noun.common.Const.Header.REFRESH_TOKEN
import com.doteloper.noun.common.CookieUtils
import com.doteloper.noun.security.domain.TokenInfo
import com.doteloper.noun.security.domain.service.TokenProvider
import io.jsonwebtoken.ExpiredJwtException
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.core.annotation.Order
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.util.StringUtils
import org.springframework.web.filter.OncePerRequestFilter

@Order(1)
@Component
class JwtAuthenticationFilter(
    private val tokenProvider: TokenProvider,
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain,
    ) {
        if (checkWhiteList(request)) {
            resolveAccessToken(request)?.let { token ->
                handleAuthServlet(request, response) {
                    try {
                        (tokenProvider.getAuthentication(token) to token)
                    } catch (e: ExpiredJwtException) {
                        val prevAccessToken = resolveAccessToken(request) ?: throw e
                        val refreshToken = resolveRefreshToken(request) ?: throw e

                        reissueAccessToken(prevAccessToken, refreshToken, response)
                    }
                }
            }
        }

        filterChain.doFilter(request, response)
    }

    private fun reissueAccessToken(prevAccessToken: String, refreshToken: String, response: HttpServletResponse): Pair<Authentication, String> {
        val authentication = tokenProvider.validateRefreshToken(prevAccessToken, refreshToken)
        val newAccessToken = tokenProvider.createAccessToken(authentication)
        val newRefreshToken = tokenProvider.createRefreshToken(authentication)

        // 새 토큰을 쿠키에도 저장
        CookieUtils.addTokenCookies(response, newAccessToken, newRefreshToken)

        return (authentication to newAccessToken)
    }

    private fun handleAuthServlet(
        request: HttpServletRequest, response: HttpServletResponse, resolveAuthInfo: () -> Pair<Authentication, String>,
    ) = try {
        val (authentication, _) = resolveAuthInfo()
        SecurityContextHolder.getContext().authentication = authentication
    } catch (e: Exception) {
        request.setAttribute("exception", e)
    }

    /**
     * Access Token 추출: 1) Authorization 헤더 -> 2) 쿠키 순서로 확인
     */
    private fun resolveAccessToken(request: HttpServletRequest): String? {
        // 1. Authorization 헤더에서 먼저 확인
        resolveTokenFromHeader(request, ACCESS_TOKEN)?.let { return it }

        // 2. 쿠키에서 확인
        return CookieUtils.getTokenFromCookie(request, CookieUtils.ACCESS_TOKEN_COOKIE)
    }

    /**
     * Refresh Token 추출: 1) REFRESH-TOKEN 헤더 -> 2) 쿠키 순서로 확인
     */
    private fun resolveRefreshToken(request: HttpServletRequest): String? {
        // 1. 헤더에서 먼저 확인
        resolveTokenFromHeader(request, REFRESH_TOKEN)?.let { return it }

        // 2. 쿠키에서 확인
        return CookieUtils.getTokenFromCookie(request, CookieUtils.REFRESH_TOKEN_COOKIE)
    }

    private fun resolveTokenFromHeader(request: HttpServletRequest, headerName: String): String? {
        val bearerToken = request.getHeader(headerName)

        return if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(TokenInfo.TokenGrantType.BEARER.value)) {
            bearerToken.substring(7)
        } else null
    }

    private fun checkWhiteList(request: HttpServletRequest) =
        !Const.Security.PERMIT_ALL.any { request.servletPath.contains(it.removeSuffix("/**")) }
}
