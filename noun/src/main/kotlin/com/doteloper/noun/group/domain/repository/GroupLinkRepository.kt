package com.doteloper.noun.group.domain.repository

import com.doteloper.noun.group.domain.entity.GroupLink
import java.util.*

interface GroupLinkRepository {
    fun findByMyIdAndMemberId(myId: UUID, memberId: UUID): GroupLink
}