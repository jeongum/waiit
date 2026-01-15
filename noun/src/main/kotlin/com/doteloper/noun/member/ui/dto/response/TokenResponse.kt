package com.doteloper.noun.member.ui.dto.response

import com.doteloper.noun.security.domain.TokenInfo
import com.doteloper.noun.security.domain.TokenInfo.TokenGrantType

data class TokenResponse(
    val grantType: TokenGrantType = TokenGrantType.BEARER,
    val accessToken: String,
    val refreshToken: String,
) {
    companion object {
        fun from(tokenInfo: TokenInfo) = TokenResponse(
            grantType = tokenInfo.grantType,
            accessToken = tokenInfo.accessToken,
            refreshToken = tokenInfo.refreshToken
        )
    }
}