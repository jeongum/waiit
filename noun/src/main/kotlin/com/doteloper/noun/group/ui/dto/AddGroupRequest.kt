package com.doteloper.noun.group.ui.dto

import com.doteloper.noun.group.application.dto.GroupBuildCommand
import com.doteloper.noun.group.domain.entity.GroupRelationship
import java.util.*

data class AddGroupRequest(
    val invitationCode: String,
    val relationship: GroupRelationship,
) {
    fun toCommand(myId: UUID): GroupBuildCommand = GroupBuildCommand(
        myId, invitationCode, relationship
    )
}
