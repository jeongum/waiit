package com.doteloper.noun.member.domain.entity

import java.time.LocalDateTime
import java.util.*

sealed interface Member {
    val id: UUID
    val email: String
    val name: String
    val password: String
    val invitationCode: String
    val agreement: MemberAgreement
    val createdDate: LocalDateTime
    val deletedDate: LocalDateTime?

    fun updateName(name: String): Member
    fun updatePassword(password: String): Member
    fun updateMarketingAgreement(agreement: Boolean): Member
    fun updateServiceAgreement(): Member
}