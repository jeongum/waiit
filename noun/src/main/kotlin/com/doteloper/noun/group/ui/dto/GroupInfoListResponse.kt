package com.doteloper.noun.group.ui.dto

import com.doteloper.noun.common.IdConverter
import com.doteloper.noun.group.application.dto.GroupInfoListDto
import com.doteloper.noun.group.domain.entity.GroupRelationship
import com.doteloper.noun.group.domain.entity.GroupState

data class GroupInfoListResponse(
    val groupInfo: List<GroupInfoResponse>,
) {
    data class GroupInfoResponse(
        val memberId: String,
        val memberName: String,
        val relationship: GroupRelationship,
        val relationshipState: GroupState,
        val recentDangerCount: Long,
    ) {
        constructor(dto: GroupInfoListDto.GroupInfoDto) : this(
            memberId = IdConverter.encryptUUID(dto.memberId),
            memberName = dto.memberName,
            relationship = dto.relationship,
            relationshipState = dto.relationshipState,
            recentDangerCount = dto.recentDangerCount
        )
    }

    companion object {
        fun from(dto: GroupInfoListDto) = GroupInfoListResponse(dto.groupInfo.map { GroupInfoResponse(it) })
    }
}
