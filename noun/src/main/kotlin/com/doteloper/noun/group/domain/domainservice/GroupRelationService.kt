package com.doteloper.noun.group.domain.domainservice

import com.doteloper.noun.exception.ErrorCode.Companion.NOT_FOUND_GROUP_INFO
import com.doteloper.noun.group.domain.entity.Group
import com.doteloper.noun.group.domain.entity.GroupLink
import com.doteloper.noun.group.domain.entity.GroupRelationship
import com.doteloper.noun.group.domain.repository.GroupLinkRepository
import com.doteloper.noun.group.domain.repository.GroupRepository
import com.gipi.noun.exception.CustomException
import org.springframework.stereotype.Service
import java.util.*

@Service
class GroupRelationService(
    private val groupRepository: GroupRepository,
) {
    fun updateGroupRelationship(myId: UUID, memberId: UUID, relationship: GroupRelationship): Group {
        val group = groupRepository.findByMyIdAndGroupMemberId(myId, memberId)
            ?: throw CustomException(NOT_FOUND_GROUP_INFO)
        val updatedGroup = group.updateRelationship(relationship)

        groupRepository.save(updatedGroup)

        return updatedGroup
    }
}