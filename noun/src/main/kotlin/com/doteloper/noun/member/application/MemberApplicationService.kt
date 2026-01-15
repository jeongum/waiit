package com.doteloper.noun.member.application

import com.doteloper.noun.group.domain.domainservice.GroupLinkService
import com.doteloper.noun.member.domain.entity.Member
import com.doteloper.noun.member.domain.repository.FcmTokenRepository
import com.doteloper.noun.member.domain.repository.MemberRepository
import com.doteloper.noun.notification.domain.Notification
import com.doteloper.noun.notification.domain.NotificationRepository
import com.doteloper.noun.security.domain.service.TokenDeleter
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional
class MemberApplicationService(
    private val memberRepository: MemberRepository,
    private val fcmTokenRepository: FcmTokenRepository,
    private val passwordEncoder: PasswordEncoder,
    private val tokenDeleter: TokenDeleter,
    private val groupLinkService: GroupLinkService,
    private val notificationRepository: NotificationRepository,
) {
    @Transactional(readOnly = true)
    fun getInfo(id: UUID): Member {
        return memberRepository.findByIdOrThrow(id)
    }

    @Transactional(readOnly = true)
    fun getNotifications(id: UUID): List<Notification> {
        return notificationRepository.findAllByMemberId(id)
    }

    fun updateName(id: UUID, name: String): Member {
        return update(id) { member ->
            member.updateName(name)
        }
    }

    fun updatePassword(id: UUID, password: String): Member {
        return update(id) { member ->
            member.updatePassword(passwordEncoder.encode(password))
        }
    }

    fun updateMarketingAgreement(id: UUID, agreement: Boolean): Member {
        return update(id) { member ->
            member.updateMarketingAgreement(agreement)
        }
    }

    fun updateServiceAgreement(id: UUID): Member {
        return update(id) { member ->
            member.updateServiceAgreement()
        }
    }

    fun delete(accessToken: String, id: UUID) {
        tokenDeleter.delete(accessToken, id)
        fcmTokenRepository.deleteByMemberId(id)
        groupLinkService.deleteAllGroupsByMemberId(id)
        // 멤버 삭제 - 분석, 등등
    }

    private fun update(id: UUID, update: (Member) -> Member): Member {
        return memberRepository.findByIdOrThrow(id)
            .let(update)
            .let(memberRepository::save)
    }
}