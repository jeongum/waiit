package com.doteloper.noun.analysis.domain.entity

import java.time.LocalDateTime
import java.time.YearMonth
import java.util.*

data class MemberAnalysis(
    val memberId: UUID,
    val activeCount: Int = 10,
    val analysisIdList: List<UUID> = emptyList(),
    val lastAnalysisDate: LocalDateTime? = null,
    val createdDate: LocalDateTime = LocalDateTime.now(),
) {
    fun doRefreshUsage(): Boolean {
        if (lastAnalysisDate == null) return false

        val currentMonth = YearMonth.now()
        val previousMonth = currentMonth.minusMonths(1)
        val analysisMonth = YearMonth.from(lastAnalysisDate)

        return analysisMonth <= previousMonth
    }

    fun checkExceedUsage(): Boolean {
        return activeCount <= 0
    }

    fun updateActiveCount(activeCount: Int): MemberAnalysis {
        return this.copy(activeCount = activeCount)
    }

    fun addHistory(analysis: Analysis): MemberAnalysis {
        return this.analysisIdList.toMutableList()
            .also { it.add(analysis.id) }
            .let {
                this.copy(
                    activeCount = activeCount - 1,
                    analysisIdList = it,
                    lastAnalysisDate = LocalDateTime.now()
                )
            }
    }

    fun removeHistory(analysis: Analysis): MemberAnalysis {
        return this.analysisIdList.toMutableList()
            .also { it.remove(analysis.id) }
            .let { this.copy(analysisIdList = it) }
    }
}