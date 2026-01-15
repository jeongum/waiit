package com.doteloper.noun.group.ui.dto

import com.doteloper.noun.common.IdConverter
import com.doteloper.noun.group.application.dto.GroupUpdateCommand
import com.doteloper.noun.group.domain.entity.GroupRelationship
import java.util.*

data class UpdateGroupRelationshipRequest(
    val id: String,
    val relationship: GroupRelationship,
) {
    fun toCommand(myId: UUID): GroupUpdateCommand = GroupUpdateCommand(
        myId = myId,
        memberId = IdConverter.decryptUUID(id),
        relationship = relationship
    )
}
