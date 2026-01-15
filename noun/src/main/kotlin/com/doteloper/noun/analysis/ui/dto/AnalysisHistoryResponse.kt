package com.doteloper.noun.analysis.ui.dto

import com.doteloper.noun.analysis.domain.entity.Analysis
import com.doteloper.noun.common.IdConverter
import java.time.LocalDateTime

data class AnalysisHistoryResponse(
    val histories: List<HistoryResponse>
) {
    data class HistoryResponse(
        val historyId: String,
        val message: String,
        val maxSimilarity: Double,
        val avgSimilarity: Double,
        val createdAt: LocalDateTime
    )

    companion object {
        fun from(analysisList: List<Analysis>) =
            AnalysisHistoryResponse(histories = analysisList.map {
                HistoryResponse(
                    historyId = IdConverter.encryptUUID(it.id),
                    message = it.message,
                    maxSimilarity = it.maxSimilarity,
                    avgSimilarity = it.avgSimilarity,
                    createdAt = it.createdDate
                )
            }.sortedBy { it.createdAt })
    }
}
