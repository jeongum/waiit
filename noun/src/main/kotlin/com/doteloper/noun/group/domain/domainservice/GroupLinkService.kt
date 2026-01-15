package com.doteloper.noun.group.domain.domainservice

import com.doteloper.noun.group.domain.entity.GroupLink
import com.doteloper.noun.group.domain.entity.GroupRelationship
import com.doteloper.noun.group.domain.repository.GroupLinkRepository
import com.doteloper.noun.group.domain.repository.GroupRepository
import org.springframework.stereotype.Service
import java.util.*

@Service
class GroupLinkService(
    private val groupLinkRepository: GroupLinkRepository,
    private val groupRepository: GroupRepository,
) {
    fun createGroupLink(myId: UUID, memberId: UUID, relationship: GroupRelationship): GroupLink {
        val groupLink = GroupLink.create(myId, memberId, relationship)

        groupRepository.save(groupLink.myGroup)
        groupRepository.save(groupLink.memberGroup)

        return groupLink
    }

    fun acceptGroupRequest(myId: UUID, memberId: UUID): GroupLink {
        val existedLink = groupLinkRepository.findByMyIdAndMemberId(myId, memberId)

        val newMyGroup = existedLink.myGroup.acceptRequest()
        val newMemberGroup = existedLink.memberGroup.acceptRequest()

        groupRepository.save(newMyGroup)
        groupRepository.save(newMemberGroup)

        return GroupLink(newMyGroup, newMemberGroup)
    }

    fun deleteAllGroupsByMemberId(myId: UUID) {
        val groups = groupRepository.findByMyId(myId)
        groups.forEach { groupRepository.deleteById(it.id) }
    }
}