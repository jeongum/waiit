package com.doteloper.noun.member.domain.entity

import java.util.*

data class MemberRefreshToken(
    val memberId: UUID,
    private val refreshToken: String
) {
    private val reissueCount = 0

    fun updateRefreshToken(refreshToken: String): MemberRefreshToken {
        return this.copy(refreshToken = refreshToken)
    }

    fun validateRefreshToken(refreshToken: String) =
        this.refreshToken == refreshToken
}
