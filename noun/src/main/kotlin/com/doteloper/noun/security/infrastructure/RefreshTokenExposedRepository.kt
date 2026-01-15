package com.doteloper.noun.security.infrastructure

import com.doteloper.noun.security.domain.RefreshToken
import com.doteloper.noun.security.domain.repository.RefreshTokenRepository
import com.doteloper.noun.security.infrastructure.entity.RefreshTokenEntity
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import org.springframework.stereotype.Repository
import java.util.*

@Repository
class RefreshTokenExposedRepository : RefreshTokenRepository {
    override fun save(refreshToken: RefreshToken) {
        if (update(refreshToken) == 0) {
            RefreshTokenEntity.insert {
                it[id] = refreshToken.memberId
                it[this.refreshToken] = refreshToken.refreshToken
            }
        }
    }

    private fun update(refreshToken: RefreshToken): Int {
        return RefreshTokenEntity.update({ RefreshTokenEntity.id eq refreshToken.memberId }) {
            it[RefreshTokenEntity.refreshToken] = refreshToken.refreshToken
        }
    }

    override fun findByMemberId(memberId: UUID): RefreshToken? {
        return RefreshTokenEntity.selectAll()
            .where { RefreshTokenEntity.id eq memberId }
            .firstOrNull()
            ?.let { RefreshToken(it[RefreshTokenEntity.id].value, it[RefreshTokenEntity.refreshToken]) }
    }

    override fun deleteByToken(token: String) {
        RefreshTokenEntity.deleteWhere { RefreshTokenEntity.refreshToken eq token }
    }

    override fun deleteByMemberId(memberId: UUID) {
        RefreshTokenEntity.deleteWhere { RefreshTokenEntity.id eq memberId }
    }
}