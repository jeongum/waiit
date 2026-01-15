package com.doteloper.noun.group.application.dto

import com.doteloper.noun.group.domain.entity.GroupRelationship
import java.util.*

data class GroupBuildCommand(
    val myId: UUID,
    val memberInvitationCode: String,
    val relationship: GroupRelationship,
)

data class GroupAcceptCommand(
    val myId: UUID,
    val memberId: UUID,
)
