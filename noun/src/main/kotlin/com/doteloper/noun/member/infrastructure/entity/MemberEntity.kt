package com.doteloper.noun.member.infrastructure.entity

import com.doteloper.noun.member.domain.entity.SocialType
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.datetime

object MemberEntity : UUIDTable("member") {
    val type = enumerationByName("type", 255, MemberEntityType::class)
    val email = varchar("email", 255)
    val name = varchar("name", 255)
    val invitationCode = varchar("invitation_code", 255)

    val password = varchar("password", 255).nullable()
    val socialType = enumerationByName("social_type", 255, SocialType::class).nullable()

    val serviceUseAgreement = bool("service_use_agreement")
    val privacyPolicyAgreement = bool("privacy_policy_agreement")
    val marketingAgreement = bool("marketing_agreement")

    val createdDate = datetime("created_date")
    val deletedDate = datetime("deleted_date").nullable()
}

enum class MemberEntityType {
    SOCIAL, ON_APP
}