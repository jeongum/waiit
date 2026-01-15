package com.doteloper.noun.security.domain

import java.util.*

data class RefreshToken(
    val memberId: UUID,
    val refreshToken: String,
) {
    fun validateRefreshToken(refreshToken: String): Boolean =
        this.refreshToken == refreshToken

    fun updateRefreshToken(newRefreshToken: String): RefreshToken {
        return this.copy(refreshToken = newRefreshToken)
    }
}