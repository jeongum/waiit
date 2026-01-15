package com.doteloper.noun.group.domain.entity

import java.time.LocalDateTime
import java.util.*

data class Group(
    val id: UUID,
    val myId: UUID,
    val groupMemberId: UUID,
    val relationship: GroupRelationship,
    val state: GroupState,
    val createdDate: LocalDateTime = LocalDateTime.now(),
) {
    companion object {
        fun create(
            myId: UUID,
            memberId: UUID,
            relationship: GroupRelationship,
            state: GroupState,
        ): Group {
            return Group(
                id = UUID.randomUUID(),
                myId = myId,
                groupMemberId = memberId,
                relationship = relationship,
                state = state
            )
        }
    }

    fun acceptRequest(): Group {
        return this.copy(state = GroupState.ACCEPT)
    }

    fun updateRelationship(relationship: GroupRelationship): Group {
        return this.copy(relationship = relationship)
    }
}