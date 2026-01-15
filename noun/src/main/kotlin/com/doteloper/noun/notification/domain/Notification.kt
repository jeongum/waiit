package com.doteloper.noun.notification.domain

import java.time.LocalDateTime
import java.util.*

data class Notification(
    val id: UUID = UUID.randomUUID(),
    val memberId: UUID,
    val type: NotificationType,
    val createdDate: LocalDateTime = LocalDateTime.now(),
)