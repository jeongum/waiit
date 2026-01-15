package com.doteloper.noun.notification.domain

import java.util.UUID

interface NotificationRepository {
    fun save(notification: Notification): Notification

    fun findAllByMemberId(memberId: UUID): List<Notification>

    fun send(toToken: String, notification: Notification)
}