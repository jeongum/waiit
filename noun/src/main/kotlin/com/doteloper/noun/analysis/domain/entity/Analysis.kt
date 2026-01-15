package com.doteloper.noun.analysis.domain.entity

import java.time.LocalDateTime
import java.util.*

data class Analysis(
    val id: UUID,
    val memberId: UUID,
    val message: String,
    val maxSimilarity: Double,
    val avgSimilarity: Double,
    val createdDate: LocalDateTime = LocalDateTime.now(),
) {
    fun isDangerous(): Boolean = avgSimilarity >= 80
}