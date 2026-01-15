package com.doteloper.noun.member.domain.repository

import com.doteloper.noun.member.domain.entity.MemberFcmToken
import java.util.*

interface FcmTokenRepository {
    fun save(token: MemberFcmToken): MemberFcmToken

    fun findByMemberId(memberId: UUID): MemberFcmToken?

    fun deleteByMemberId(memberId: UUID)
}