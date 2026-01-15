package com.doteloper.noun.analysis.infrastructure.entity

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.datetime

object AnalysisEntity : UUIDTable("analysis") {
    val memberId = uuid("member_id")
    val message = text("message")
    val maxSimilarity = double("max_similarity")
    val avgSimilarity = double("avg_similarity")
    val createdDate = datetime("created_date")
}