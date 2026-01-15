package com.doteloper.noun.member.infrastructure.entity

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.datetime

object MemberFcmTokenEntity : UUIDTable("member_fcm_token") {
    val memberId = uuid("member_id")
    val token = varchar("token", 255)
    val updatedDate = datetime("updated_date")
}