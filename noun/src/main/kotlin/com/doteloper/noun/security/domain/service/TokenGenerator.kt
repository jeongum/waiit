package com.doteloper.noun.security.domain.service

import com.doteloper.noun.security.domain.TokenInfo
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Component

@Component
class TokenGenerator(
    private val tokenProvider: TokenProvider,
) {
    fun generateTokenInfo(authentication: Authentication): TokenInfo {
        val accessToken = tokenProvider.createAccessToken(authentication)
        val refreshToken = tokenProvider.createRefreshToken(authentication)

        return TokenInfo(accessToken = accessToken, refreshToken = refreshToken)
    }
}