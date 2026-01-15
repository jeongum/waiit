package com.doteloper.noun.analysis.domain.repository

import com.doteloper.noun.analysis.domain.entity.Analysis
import java.util.*

interface AnalysisRepository {
    fun calculate(memberId: UUID, message: String): Analysis

    fun save(analysis: Analysis): Analysis

    fun findById(id: UUID): Analysis?
    fun findByIds(ids: List<UUID>): List<Analysis>

    fun deleteById(id: UUID)
}