package com.doteloper.noun.analysis.domain.domainservice

import com.doteloper.noun.analysis.domain.repository.AnalysisRepository
import com.doteloper.noun.analysis.domain.repository.MemberAnalysisRepository
import com.doteloper.noun.exception.ErrorCode
import com.gipi.noun.exception.CustomException
import org.springframework.stereotype.Service
import java.util.*

@Service
class AnalysisRemoveService(
    private val memberAnalysisFactory: MemberAnalysisFactory,
    private val memberAnalysisRepository: MemberAnalysisRepository,
    private val analysisRepository: AnalysisRepository,
) {
    fun removeAnalysis(memberId: UUID, analysisId: UUID) {
        val analysis = analysisRepository.findById(analysisId) ?: throw CustomException(ErrorCode.NO_HISTORY_ID)

        memberAnalysisFactory.getByMemberId(memberId)
            .removeHistory(analysis)
            .let(memberAnalysisRepository::save)

        analysisRepository.deleteById(analysis.id)
    }
}