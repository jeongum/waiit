package com.doteloper.noun.group.infrastructure

import com.doteloper.noun.exception.ErrorCode
import com.doteloper.noun.group.domain.entity.GroupLink
import com.doteloper.noun.group.domain.repository.GroupLinkRepository
import com.doteloper.noun.group.domain.repository.GroupRepository
import com.gipi.noun.exception.CustomException
import org.springframework.stereotype.Repository
import java.util.*

@Repository
class GroupLinkExposedRepository(
    private val groupRepository: GroupRepository,
) : GroupLinkRepository {
    override fun findByMyIdAndMemberId(myId: UUID, memberId: UUID): GroupLink {
        val myGroup = groupRepository.findByMyIdAndGroupMemberId(myId, memberId)
            ?: throw CustomException(ErrorCode.NOT_FOUND_GROUP_INFO)
        val memberGroup = groupRepository.findByMyIdAndGroupMemberId(memberId, myId)
            ?: throw CustomException(ErrorCode.NOT_FOUND_GROUP_INFO)

        return GroupLink(myGroup, memberGroup)
    }

}