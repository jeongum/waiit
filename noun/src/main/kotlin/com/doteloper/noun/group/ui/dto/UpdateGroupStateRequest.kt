package com.doteloper.noun.group.ui.dto

import com.doteloper.noun.common.IdConverter
import com.doteloper.noun.group.application.dto.GroupAcceptCommand
import java.util.*

data class UpdateGroupStateRequest(
    val id: String,
) {
    fun toCommand(myId: UUID): GroupAcceptCommand = GroupAcceptCommand(
        myId = myId,
        memberId = IdConverter.decryptUUID(id),
    )
}
