package com.doteloper.noun.member.domain.repository

import com.doteloper.noun.member.domain.entity.Member
import com.doteloper.noun.member.domain.entity.SocialType
import java.util.*

interface MemberRepository {
    fun save(member: Member): Member

    fun existByEmail(email: String): Boolean

    fun findByIdOrThrow(id: UUID): Member

    fun findById(id: UUID): Member?

    fun findByEmail(email: String): Member?

    fun findByEmailAndSocialType(email: String, socialType: SocialType): Member?

    fun findByInvitationCodeOrThrow(invitationCode: String): Member
}