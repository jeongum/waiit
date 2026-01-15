package com.doteloper.noun.notification.infrastructure.entity

import com.doteloper.noun.notification.domain.NotificationType
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.datetime

object NotificationEntity: UUIDTable("notification") {
    val memberId = uuid("member_id")
    val type = enumerationByName("type", 20, NotificationType::class)
    val createdDate = datetime("created_date")
}