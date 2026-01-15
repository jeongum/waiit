package com.doteloper.noun.group.application

import com.doteloper.noun.group.application.dto.*
import com.doteloper.noun.group.domain.domainservice.GroupLinkService
import com.doteloper.noun.group.domain.domainservice.GroupRelationService
import com.doteloper.noun.group.domain.entity.Group
import com.doteloper.noun.group.domain.entity.GroupLink
import com.doteloper.noun.group.domain.repository.GroupRepository
import com.doteloper.noun.member.domain.repository.MemberRepository
import com.doteloper.noun.notification.domain.NotificationSendingService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional
class GroupApplicationService(
    private val groupLinkService: GroupLinkService,
    private val groupRelationService: GroupRelationService,
    private val memberRepository: MemberRepository,
    private val groupRepository: GroupRepository,
    private val notificationSendingService: NotificationSendingService,
) {
    fun requestGroup(command: GroupBuildCommand): GroupLink {
        val member = memberRepository.findByInvitationCodeOrThrow(command.memberInvitationCode)
        val groupLink = groupLinkService.createGroupLink(command.myId, member.id, command.relationship)

        notificationSendingService.sendAddGroupNotification(member.id)

        return groupLink
    }

    fun acceptGroup(command: GroupAcceptCommand): GroupLink {
        val member = memberRepository.findByIdOrThrow(command.memberId)
        val groupLink = groupLinkService.acceptGroupRequest(command.myId, command.memberId)

        notificationSendingService.sendAcceptGroupNotification(member.id)

        return groupLink
    }

    fun getAllMyGroupInfo(command: GroupGetInfoCommand): GroupInfoListDto {
        val groupInfo = groupRepository.findByMyId(command.myId).map { group ->
            getGroupInfoCase(group)
        }

        return GroupInfoListDto(groupInfo)
    }

    private fun getGroupInfoCase(group: Group): GroupInfoListDto.GroupInfoDto {
        val member = memberRepository.findByIdOrThrow(group.groupMemberId)

        return GroupInfoListDto.GroupInfoDto(
            member.id,
            member.name,
            group.relationship,
            group.state,
            1  // TODO GetRecentDangerCount
        )
    }

    fun updateRelationship(command: GroupUpdateCommand): Group {
        val group = groupRelationService.updateGroupRelationship(command.myId, command.memberId, command.relationship)

        return group
    }

    fun deleteByMyIdAndMemberId(myId: UUID, memberId: UUID) {
        groupRepository.deleteByMyIdAndGroupMemberId(memberId, myId)
    }
}