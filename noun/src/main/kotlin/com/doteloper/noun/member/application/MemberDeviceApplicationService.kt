package com.doteloper.noun.member.application

import com.doteloper.noun.member.domain.domainservice.MemberDeviceService
import com.doteloper.noun.member.domain.entity.MemberFcmToken
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional
class MemberDeviceApplicationService(
    private val memberDeviceService: MemberDeviceService,
) {
    fun putFcmToken(id: UUID, token: String): MemberFcmToken {
        return memberDeviceService.saveFcmToken(id, token)
    }
}