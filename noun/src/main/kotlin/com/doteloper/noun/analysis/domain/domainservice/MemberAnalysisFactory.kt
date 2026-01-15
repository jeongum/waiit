package com.doteloper.noun.analysis.domain.domainservice

import com.doteloper.noun.analysis.domain.entity.MemberAnalysis
import com.doteloper.noun.analysis.domain.repository.MemberAnalysisRepository
import com.doteloper.noun.member.domain.repository.MemberRepository
import org.springframework.stereotype.Service
import java.util.*

@Service
class MemberAnalysisFactory(
    private val memberRepository: MemberRepository,
    private val memberAnalysisRepository: MemberAnalysisRepository,
) {
    fun getByMemberId(memberId: UUID): MemberAnalysis {
        memberRepository.findByIdOrThrow(memberId)

        return memberAnalysisRepository.findByMemberId(memberId).let {
            if (it == null) {
                createMemberAnalysis(memberId)
            } else {
                checkAndRefreshMemberAnalysis(it)
            }
        }
    }

    private fun createMemberAnalysis(memberId: UUID): MemberAnalysis {
        return MemberAnalysis(memberId)
            .let { memberAnalysisRepository.save(it) }
    }

    private fun checkAndRefreshMemberAnalysis(memberAnalysis: MemberAnalysis): MemberAnalysis {
        return if (memberAnalysis.doRefreshUsage()) {
            memberAnalysis.updateActiveCount(10)
                .let { memberAnalysisRepository.save(it) }
        } else memberAnalysis
    }
}