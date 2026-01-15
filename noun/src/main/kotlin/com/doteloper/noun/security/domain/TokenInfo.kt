package com.doteloper.noun.security.domain

data class TokenInfo(
    val grantType: TokenGrantType = TokenGrantType.BEARER,
    val accessToken: String,
    val refreshToken: String,
) {
    enum class TokenGrantType(val value: String) {
        BEARER("Bearer")
    }
}
