package com.doteloper.noun.security.domain.repository

import com.doteloper.noun.security.domain.RefreshToken
import java.util.UUID

interface RefreshTokenRepository {
    fun save(refreshToken: RefreshToken)

    fun findByMemberId(memberId: UUID): RefreshToken?

    fun deleteByToken(token: String)
    fun deleteByMemberId(memberId: UUID)
}