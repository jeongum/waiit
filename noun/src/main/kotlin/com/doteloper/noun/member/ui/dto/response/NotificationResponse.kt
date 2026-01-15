package com.doteloper.noun.member.ui.dto.response

import com.doteloper.noun.notification.domain.Notification
import java.time.LocalDateTime

data class NotificationResponse (
    val type: String,
    val title: String,
    val description: String,
    val createdAt: LocalDateTime
) {
    constructor(notification: Notification) : this(
        type = notification.type.name,
        title = notification.type.title,
        description = notification.type.body,
        createdAt = notification.createdDate
    )
}
