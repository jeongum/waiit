package com.doteloper.noun.group.application.dto

import com.doteloper.noun.group.domain.entity.GroupRelationship
import com.doteloper.noun.group.domain.entity.GroupState
import java.util.*

data class GroupInfoListDto(
    val groupInfo: List<GroupInfoDto>,
) {
    data class GroupInfoDto(
        val memberId: UUID,
        val memberName: String,
        val relationship: GroupRelationship,
        val relationshipState: GroupState,
        val recentDangerCount: Long,
    )
}
