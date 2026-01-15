package com.doteloper.noun.analysis.domain.domainservice

import com.doteloper.noun.analysis.domain.entity.Analysis
import com.doteloper.noun.group.domain.repository.GroupRepository
import com.doteloper.noun.notification.domain.NotificationSendingService
import org.springframework.stereotype.Service
import java.util.*

@Service
class AnalysisNotificationService(
    private val notificationSendingService: NotificationSendingService,
    private val groupRepository: GroupRepository,
) {
    fun notifyAnalysisResult(memberId: UUID, analysis: Analysis) {
        // Notification: Complete Analysis
        notificationSendingService.sendCompleteAnalysisNotification(memberId)

        // Notification: Danger To Group
        if (analysis.isDangerous()) {
            groupRepository.findByMyId(memberId).map {
                notificationSendingService.sendGroupAlertNotification(it.groupMemberId)
            }
        }
    }
}