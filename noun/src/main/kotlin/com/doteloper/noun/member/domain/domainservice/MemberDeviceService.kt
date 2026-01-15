package com.doteloper.noun.member.domain.domainservice

import com.doteloper.noun.member.domain.entity.MemberFcmToken
import com.doteloper.noun.member.domain.repository.FcmTokenRepository
import com.doteloper.noun.member.domain.repository.MemberRepository
import org.springframework.stereotype.Service
import java.util.*

@Service
class MemberDeviceService(
    private val memberRepository: MemberRepository,
    private val fcmTokenRepository: FcmTokenRepository,
) {
    fun saveFcmToken(memberId: UUID, token: String): MemberFcmToken {
        memberRepository.findByIdOrThrow(memberId)

        return updateOrCreateFcmToken(memberId, token)
            .let { fcmTokenRepository.save(it) }
    }

    private fun updateOrCreateFcmToken(memberId: UUID, token: String): MemberFcmToken {
        val existedToken = fcmTokenRepository.findByMemberId(memberId)

        return if (existedToken != null) {
            existedToken.updateToken(token)
        } else {
            MemberFcmToken.from(memberId, token)
        }
    }
}