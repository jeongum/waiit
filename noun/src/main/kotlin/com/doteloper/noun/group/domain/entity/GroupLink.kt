package com.doteloper.noun.group.domain.entity

import java.util.*

data class GroupLink(
    val myGroup: Group,
    val memberGroup: Group,
) {
    companion object {
        fun create(myId: UUID, memberId: UUID, relationship: GroupRelationship): GroupLink {
            val myGroup = Group.create(
                myId, memberId, relationship, GroupState.REQUESTING
            )

            val memberGroup = Group.create(
                memberId, myId, GroupRelationship.ETC, GroupState.REQUESTED
            )

            return GroupLink(myGroup, memberGroup)
        }
    }
}
