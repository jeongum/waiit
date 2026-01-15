package com.doteloper.noun.notification.infrastructure

import com.doteloper.noun.notification.domain.NotificationType

data class FcmRequest(
    val message: FcmMessage
) {
    data class FcmMessage(
        val token: String, val notification: FcmNotification
    ) {
        data class FcmNotification(
            val body: String, val title: String
        ) {
            constructor(notificationType: NotificationType) : this(
                title = notificationType.title, body = notificationType.body
            )
        }
    }
}
