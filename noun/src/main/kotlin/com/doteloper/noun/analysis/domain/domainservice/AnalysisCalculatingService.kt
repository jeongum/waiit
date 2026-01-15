package com.doteloper.noun.analysis.domain.domainservice

import com.doteloper.noun.analysis.domain.entity.Analysis
import com.doteloper.noun.analysis.domain.entity.MemberAnalysis
import com.doteloper.noun.analysis.domain.repository.AnalysisRepository
import com.doteloper.noun.analysis.domain.repository.MemberAnalysisRepository
import com.doteloper.noun.exception.ErrorCode
import com.gipi.noun.exception.CustomException
import org.springframework.stereotype.Service
import java.util.*

@Service
class AnalysisCalculatingService(
    private val analysisRepository: AnalysisRepository,
    private val memberAnalysisFactory: MemberAnalysisFactory,
    private val memberAnalysisRepository: MemberAnalysisRepository,
) {
    fun calculate(memberId: UUID, message: String): Analysis {
        val memberAnalysis = getAvailableMemberAnalysis(memberId)

        return analysisRepository.calculate(memberId, message)
            .let { analysisRepository.save(it) }
            .also { putMemberAnalysis(it, memberAnalysis) }
    }

    private fun putMemberAnalysis(analysis: Analysis, memberAnalysis: MemberAnalysis) {
        memberAnalysis.addHistory(analysis)
            .let { memberAnalysisRepository.save(it) }
    }

    private fun getAvailableMemberAnalysis(memberId: UUID): MemberAnalysis {
        return memberAnalysisFactory.getByMemberId(memberId)
            .also { if (it.checkExceedUsage()) throw CustomException(ErrorCode.ALREADY_EXCEED_COUNT) }
    }
}
