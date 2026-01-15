package com.doteloper.noun.group.infrastructure.entity

import com.doteloper.noun.group.domain.entity.GroupRelationship
import com.doteloper.noun.group.domain.entity.GroupState
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.datetime

object GroupEntity : UUIDTable("group") {
    val myId = uuid("my_id")
    val groupMemberId = uuid("group_member_id")
    val relationship = enumerationByName("relationship", 20, GroupRelationship::class)
    val state = enumerationByName("state", 20, GroupState::class)
    val createdDate = datetime("created_date")

    init {
        index(columns = arrayOf(myId, groupMemberId), isUnique = true)
    }
}