package com.doteloper.noun.member.infrastructure

import com.doteloper.noun.member.domain.entity.MemberFcmToken
import com.doteloper.noun.member.domain.repository.FcmTokenRepository
import com.doteloper.noun.member.infrastructure.entity.MemberFcmTokenEntity
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.springframework.stereotype.Repository
import java.util.*

@Repository
class FcmTokenExposedRepository : FcmTokenRepository {
    override fun save(token: MemberFcmToken): MemberFcmToken {
        if (update(token) == 0) {
            MemberFcmTokenEntity.insert {
                it[id] = token.id
                it[memberId] = token.memberId
                it[this.token] = token.token
                it[updatedDate] = token.updatedDate
            }
        }

        return token
    }

    private fun update(token: MemberFcmToken): Int {
        return MemberFcmTokenEntity.update({ MemberFcmTokenEntity.id eq token.id }) {
            it[memberId] = token.memberId
            it[this.token] = token.token
            it[updatedDate] = token.updatedDate
        }
    }

    override fun findByMemberId(memberId: UUID): MemberFcmToken? {
        return MemberFcmTokenEntity.selectAll()
            .where { MemberFcmTokenEntity.memberId eq memberId }
            .firstOrNull()
            ?.let(::toFcmToken)
    }

    override fun deleteByMemberId(memberId: UUID) {
        MemberFcmTokenEntity
            .deleteWhere { MemberFcmTokenEntity.memberId eq memberId }
    }

    private fun toFcmToken(result: ResultRow): MemberFcmToken {
        return MemberFcmToken(
            id = result[MemberFcmTokenEntity.id].value,
            memberId = result[MemberFcmTokenEntity.memberId],
            token = result[MemberFcmTokenEntity.token],
            updatedDate = result[MemberFcmTokenEntity.updatedDate]
        )
    }
}

