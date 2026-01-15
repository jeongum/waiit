package com.doteloper.noun.analysis.application

import com.doteloper.noun.analysis.domain.domainservice.AnalysisCalculatingService
import com.doteloper.noun.analysis.domain.domainservice.AnalysisNotificationService
import com.doteloper.noun.analysis.domain.domainservice.AnalysisRemoveService
import com.doteloper.noun.analysis.domain.domainservice.MemberAnalysisFactory
import com.doteloper.noun.analysis.domain.entity.Analysis
import com.doteloper.noun.analysis.domain.repository.AnalysisRepository
import org.jetbrains.exposed.sql.transactions.transaction
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class AnalysisApplicationService(
    private val memberAnalysisFactory: MemberAnalysisFactory,
    private val analysisCalculatingService: AnalysisCalculatingService,
    private val analysisNotificationService: AnalysisNotificationService,
    private val analysisRemoveService: AnalysisRemoveService,
    private val analysisRepository: AnalysisRepository,
) {
    @Transactional
    fun getAvailableCount(memberId: UUID): Int {
        return memberAnalysisFactory.getByMemberId(memberId).activeCount
    }

    fun calculateAnalysis(memberId: UUID, message: String): Analysis {
        return transaction { analysisCalculatingService.calculate(memberId, message) }
            .also { transaction { analysisNotificationService.notifyAnalysisResult(memberId, it) } }
    }

    @Transactional
    fun getAnalysisHistories(memberId: UUID): List<Analysis> {
        return memberAnalysisFactory.getByMemberId(memberId).analysisIdList
            .let { analysisRepository.findByIds(it) }
    }

    @Transactional
    fun deleteAnalysisHistory(memberId: UUID, analysisId: UUID) {
        analysisRemoveService.removeAnalysis(memberId = memberId, analysisId = analysisId)
    }
}