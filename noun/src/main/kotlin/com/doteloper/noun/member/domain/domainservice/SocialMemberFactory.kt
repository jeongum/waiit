package com.doteloper.noun.member.domain.domainservice

import com.doteloper.noun.member.domain.entity.*
import com.doteloper.noun.member.domain.repository.MemberRepository
import org.springframework.stereotype.Service

@Service
class SocialMemberFactory(
    private val memberRepository: MemberRepository,
    private val memberFactoryHelper: MemberFactoryHelper,
) {
    fun getOrCreate(socialType: SocialType, socialInfo: SocialInfo): Member {
        return memberRepository.findByEmailAndSocialType(socialInfo.email, socialType)
            ?: create(
                socialInfo.email,
                socialInfo.name,
                socialType,
                MemberAgreement(true, true, true)
            )
    }

    private fun create(email: String, name: String, socialType: SocialType, agreement: MemberAgreement): Member {
        return memberFactoryHelper.findAndSaveMember(email) {
            SocialMember.create(
                email = email,
                name = name,
                socialType = socialType,
                agreement = agreement
            )
        }
    }
}