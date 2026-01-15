package com.doteloper.noun.group.application.dto

import com.doteloper.noun.group.domain.entity.GroupRelationship
import java.util.*

data class GroupUpdateCommand(
    val myId: UUID,
    val memberId: UUID,
    val relationship: GroupRelationship,
)
