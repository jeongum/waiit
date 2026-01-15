package com.doteloper.noun.group.ui.dto

import com.doteloper.noun.common.IdConverter
import com.doteloper.noun.group.domain.entity.Group
import com.doteloper.noun.group.domain.entity.GroupLink
import com.doteloper.noun.group.domain.entity.GroupRelationship
import com.doteloper.noun.group.domain.entity.GroupState

data class GroupLinkResponse(
    val myGroup: GroupResponse,
    val memberGroup: GroupResponse,
) {
    data class GroupResponse(
        val groupMemberId: String,
        val relationship: GroupRelationship?,
        val status: GroupState,
    ) {
        constructor(group: Group) : this(
            IdConverter.encryptUUID(group.groupMemberId),
            group.relationship,
            group.state
        )
    }

    companion object {
        fun from(groupLink: GroupLink): GroupLinkResponse {
            return GroupLinkResponse(
                myGroup = GroupResponse(groupLink.myGroup),
                memberGroup = GroupResponse(groupLink.memberGroup)
            )
        }
    }
}
