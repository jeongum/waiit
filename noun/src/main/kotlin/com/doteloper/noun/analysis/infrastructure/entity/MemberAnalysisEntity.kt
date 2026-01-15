package com.doteloper.noun.analysis.infrastructure.entity

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.datetime

object MemberAnalysisEntity : UUIDTable("member_analysis") {
    val activeCount = integer("active_count")
    val analysisIdList = text("analysis_id_list")
    val lastAnalysisDate = datetime("last_analysis_date").nullable()
    val createdDate = datetime("created_date")
}