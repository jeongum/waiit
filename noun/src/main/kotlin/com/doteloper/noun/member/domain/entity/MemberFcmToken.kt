package com.doteloper.noun.member.domain.entity

import java.time.LocalDateTime
import java.util.*

data class MemberFcmToken(
    val id: UUID,
    val memberId: UUID,
    val token: String,
    val updatedDate: LocalDateTime = LocalDateTime.now(),
) {
    fun updateToken(token: String): MemberFcmToken = this.copy(token = token, updatedDate = LocalDateTime.now())

    companion object {
        fun from(memberId: UUID, token: String): MemberFcmToken {
            return MemberFcmToken(
                id = UUID.randomUUID(),
                memberId = memberId,
                token = token,
            )
        }
    }
}