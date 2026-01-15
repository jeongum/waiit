package com.doteloper.noun.member.domain.entity

import com.doteloper.noun.exception.ErrorCode.Companion.NOT_ALLOWED_TYPE
import com.gipi.noun.exception.CustomException
import java.time.LocalDateTime
import java.util.*

data class SocialMember(
    override val id: UUID,
    override val email: String,
    override val name: String,

    override val invitationCode: String,

    override val agreement: MemberAgreement,

    override val createdDate: LocalDateTime = LocalDateTime.now(),
    override val deletedDate: LocalDateTime? = null,

    val socialType: SocialType,
) : Member {
    override val password: String
        get() = listOf(
            id, email, socialType, email
        ).joinToString("")

    override fun updateName(name: String): Member {
        return this.copy(name = name)
    }

    override fun updatePassword(password: String): Member {
        throw CustomException(NOT_ALLOWED_TYPE)
    }

    override fun updateMarketingAgreement(agreement: Boolean): Member {
        val updatedAgreement = this.agreement.updateMarketingAgreement(agreement)
        return this.copy(agreement = updatedAgreement)
    }

    override fun updateServiceAgreement(): Member {
        val updatedAgreement = this.agreement.agreeServiceAgreement()
        return this.copy(agreement = updatedAgreement)
    }

    companion object {
        fun create(email: String, name: String, socialType: SocialType, agreement: MemberAgreement): Member =
            SocialMember(
                id = UUID.randomUUID(),
                email = email,
                name = name,
                invitationCode = CodeGenerator.generateInvitationCode(email),
                agreement = agreement,
                socialType = socialType
            )
    }
}
