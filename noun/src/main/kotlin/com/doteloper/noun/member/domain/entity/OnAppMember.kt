package com.doteloper.noun.member.domain.entity

import java.time.LocalDateTime
import java.util.*

data class OnAppMember(
    override val id: UUID,
    override val email: String,
    override val name: String,
    override val password: String,

    override val invitationCode: String,

    override val agreement: MemberAgreement,

    override val createdDate: LocalDateTime = LocalDateTime.now(),
    override val deletedDate: LocalDateTime? = null,
) : Member {

    override fun updateName(name: String): Member {
        return this.copy(name = name)
    }

    override fun updatePassword(password: String): Member {
        return this.copy(password = password)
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
        fun create(email: String, password: String, name: String, agreement: MemberAgreement): Member = OnAppMember(
            id = UUID.randomUUID(),
            email = email,
            password = password,    // TokenProvider
            name = name,
            invitationCode = CodeGenerator.generateInvitationCode(email),
            agreement = agreement
        )
    }
}
