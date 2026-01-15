package com.doteloper.noun.security.domain.service

import com.doteloper.noun.security.domain.repository.DeletedTokenRepository
import com.doteloper.noun.security.domain.repository.RefreshTokenRepository
import org.springframework.stereotype.Service
import java.util.*

@Service
class TokenDeleter(
    private val deletedTokenRepository: DeletedTokenRepository,
    private val refreshTokenRepository: RefreshTokenRepository,
) {
    fun delete(token: String, memberId: UUID) {
        deletedTokenRepository.save(token)
        refreshTokenRepository.deleteByMemberId(memberId)
    }
}
