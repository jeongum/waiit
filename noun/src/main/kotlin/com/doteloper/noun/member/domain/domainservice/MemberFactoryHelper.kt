package com.doteloper.noun.member.domain.domainservice

import com.doteloper.noun.exception.ErrorCode
import com.doteloper.noun.member.domain.entity.Member
import com.doteloper.noun.member.domain.repository.MemberRepository
import com.gipi.noun.exception.CustomException
import org.springframework.stereotype.Service


@Service
class MemberFactoryHelper(
    private val memberRepository: MemberRepository,
) {
    fun findAndSaveMember(email: String, createMember: () -> Member): Member {
        if (memberRepository.existByEmail(email)) {
            throw CustomException(ErrorCode.ALREADY_EXIST_USER)
        }

        return createMember().let { memberRepository.save(it) }
    }
}