package com.doteloper.noun.group.infrastructure

import com.doteloper.noun.group.domain.entity.Group
import com.doteloper.noun.group.domain.repository.GroupRepository
import com.doteloper.noun.group.infrastructure.entity.GroupEntity
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.springframework.stereotype.Repository
import java.util.*

@Repository
class GroupExposedRepository : GroupRepository {
    override fun save(group: Group): Group {
        if (update(group) == 0) {
            GroupEntity.insert {
                it[id] = group.id
                it[myId] = group.myId
                it[groupMemberId] = group.groupMemberId
                it[relationship] = group.relationship
                it[state] = group.state
                it[createdDate] = group.createdDate
            }
        }

        return group
    }

    private fun update(group: Group): Int {
        return GroupEntity.update({ GroupEntity.id eq group.id }) {
            it[myId] = group.myId
            it[groupMemberId] = group.groupMemberId
            it[relationship] = group.relationship
            it[state] = group.state
            it[createdDate] = group.createdDate
        }
    }

    override fun findByMyId(myId: UUID): List<Group> {
        return GroupEntity.selectAll()
            .where { GroupEntity.myId eq myId }
            .map(::toGroup)
    }

    override fun findByMyIdAndGroupMemberId(myId: UUID, groupMemberId: UUID): Group? {
        return GroupEntity.selectAll()
            .where { (GroupEntity.myId eq myId) and (GroupEntity.groupMemberId eq groupMemberId) }
            .firstOrNull()
            ?.let(::toGroup)
    }

    override fun deleteById(groupId: UUID) {
        GroupEntity.deleteWhere { GroupEntity.id eq groupId }
    }

    override fun deleteByMyIdAndGroupMemberId(myId: UUID, groupMemberId: UUID) {
        GroupEntity.deleteWhere { (GroupEntity.myId eq myId) and (GroupEntity.groupMemberId eq groupMemberId) }
    }

    private fun toGroup(result: ResultRow): Group {
        return Group(
            id = result[GroupEntity.id].value,
            myId = result[GroupEntity.myId],
            groupMemberId = result[GroupEntity.groupMemberId],
            relationship = result[GroupEntity.relationship],
            state = result[GroupEntity.state],
            createdDate = result[GroupEntity.createdDate]
        )
    }
}