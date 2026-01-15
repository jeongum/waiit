package com.doteloper.noun.group.domain.repository

import com.doteloper.noun.group.domain.entity.Group
import java.util.*

interface GroupRepository {
    fun save(group: Group): Group

    fun findByMyId(myId: UUID): List<Group>

    fun findByMyIdAndGroupMemberId(myId: UUID, groupMemberId: UUID): Group?

    fun deleteById(groupId: UUID)

    fun deleteByMyIdAndGroupMemberId(myId: UUID, groupMemberId: UUID)
}