package com.doteloper.noun.notification.domain

import com.doteloper.noun.member.domain.repository.FcmTokenRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.*

@Service
class NotificationSendingService(
    private val notificationRepository: NotificationRepository,
    private val fcmTokenRepository: FcmTokenRepository,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun sendAddGroupNotification(to: UUID) = runCatching {
        sendNotification(Notification(memberId = to, type = NotificationType.ADD_GROUP))
    }.onFailure { logger.warn("fail to send notification") }

    fun sendAcceptGroupNotification(to: UUID) = runCatching {
        sendNotification(Notification(memberId = to, type = NotificationType.ACCEPT_GROUP))
    }.onFailure { logger.warn("fail to send notification") }

    fun sendGroupAlertNotification(to: UUID) = runCatching {
        sendNotification(Notification(memberId = to, type = NotificationType.GROUP_RECEIVE_MSG))
    }.onFailure { logger.warn("fail to send notification") }

    fun sendCompleteAnalysisNotification(to: UUID) = runCatching {
        sendNotification(Notification(memberId = to, type = NotificationType.COMPLETE_ANALYSIS))
    }.onFailure { logger.warn("fail to send notification") }

    private fun sendNotification(notification: Notification) {
        notificationRepository.save(notification)
        sendToDevice(notification)
    }

    private fun sendToDevice(notification: Notification) {
        val toFcmToken = fcmTokenRepository.findByMemberId(notification.memberId) ?: return
        notificationRepository.send(toFcmToken.token, notification)
    }
}