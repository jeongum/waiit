package com.doteloper.noun.analysis.domain.repository

import com.doteloper.noun.analysis.domain.entity.MemberAnalysis
import java.util.*

interface MemberAnalysisRepository {
    fun save(memberAnalysis: MemberAnalysis): MemberAnalysis

    fun findByMemberId(memberId: UUID): MemberAnalysis?
}