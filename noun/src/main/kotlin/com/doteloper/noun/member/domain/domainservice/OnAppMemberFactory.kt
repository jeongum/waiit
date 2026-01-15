package com.doteloper.noun.member.domain.domainservice

import com.doteloper.noun.member.domain.entity.Member
import com.doteloper.noun.member.domain.entity.MemberAgreement
import com.doteloper.noun.member.domain.entity.OnAppMember
import org.springframework.stereotype.Service

@Service
class OnAppMemberFactory(
    private val memberFactoryHelper: MemberFactoryHelper,
) {
    fun create(email: String, password: String, name: String, agreement: MemberAgreement): Member {
        return memberFactoryHelper.findAndSaveMember(email) {
            OnAppMember.create(
                email = email,
                password = password,
                name = name,
                agreement = agreement
            )
        }
    }
}