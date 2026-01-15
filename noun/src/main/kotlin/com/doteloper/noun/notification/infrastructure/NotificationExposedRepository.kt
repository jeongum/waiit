package com.doteloper.noun.notification.infrastructure

import com.doteloper.noun.notification.domain.Notification
import com.doteloper.noun.notification.domain.NotificationRepository
import com.doteloper.noun.notification.infrastructure.entity.NotificationEntity
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.springframework.stereotype.Repository
import java.util.*

@Repository
class NotificationExposedRepository(
    private val fcmClient: FcmClient,
) : NotificationRepository {
    override fun save(notification: Notification): Notification {
        NotificationEntity.insert {
            it[id] = notification.id
            it[memberId] = notification.memberId
            it[type] = notification.type
            it[createdDate] = notification.createdDate
        }

        return notification
    }

    override fun findAllByMemberId(memberId: UUID): List<Notification> {
        return NotificationEntity.selectAll()
            .where { NotificationEntity.memberId eq memberId }
            .map(::toNotification)
    }

    override fun send(toToken: String, notification: Notification) {
        fcmClient.sendMessage(
            FcmRequest(
                message = FcmRequest.FcmMessage(
                    token = toToken, notification = FcmRequest.FcmMessage.FcmNotification(notification.type)
                )
            )
        )
    }

    private fun toNotification(result: ResultRow): Notification {
        return Notification(
            result[NotificationEntity.id].value,
            result[NotificationEntity.memberId],
            result[NotificationEntity.type],
            result[NotificationEntity.createdDate]
        )
    }
}