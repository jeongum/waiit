package com.doteloper.noun.analysis.infrastructure

import com.doteloper.noun.analysis.domain.entity.MemberAnalysis
import com.doteloper.noun.analysis.domain.repository.MemberAnalysisRepository
import com.doteloper.noun.analysis.infrastructure.entity.MemberAnalysisEntity
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import org.springframework.stereotype.Repository
import java.util.*

@Repository
class MemberAnalysisExposedRepository : MemberAnalysisRepository {

    override fun save(memberAnalysis: MemberAnalysis): MemberAnalysis {
        if (update(memberAnalysis) == 0) {
            MemberAnalysisEntity.insert {
                it[id] = memberAnalysis.memberId
                it[activeCount] = memberAnalysis.activeCount
                it[analysisIdList] = memberAnalysis.analysisIdList.toCommaSeparatedString()
                it[lastAnalysisDate] = memberAnalysis.lastAnalysisDate
                it[createdDate] = memberAnalysis.createdDate
            }
        }

        return memberAnalysis
    }

    private fun update(memberAnalysis: MemberAnalysis): Int {
        return MemberAnalysisEntity.update({ MemberAnalysisEntity.id eq memberAnalysis.memberId }) {
            it[activeCount] = memberAnalysis.activeCount
            it[analysisIdList] = memberAnalysis.analysisIdList.toCommaSeparatedString()
            it[lastAnalysisDate] = memberAnalysis.lastAnalysisDate
            it[createdDate] = memberAnalysis.createdDate
        }
    }

    override fun findByMemberId(memberId: UUID): MemberAnalysis? {
        return MemberAnalysisEntity.selectAll().where { MemberAnalysisEntity.id eq memberId }.firstOrNull()
            ?.let(::toMemberAnalysis)
    }

    private fun toMemberAnalysis(result: ResultRow): MemberAnalysis {
        return MemberAnalysis(
            result[MemberAnalysisEntity.id].value,
            result[MemberAnalysisEntity.activeCount],
            result[MemberAnalysisEntity.analysisIdList].toUUIDList(),
            result[MemberAnalysisEntity.lastAnalysisDate],
            result[MemberAnalysisEntity.createdDate]
        )
    }

    private fun List<UUID>.toCommaSeparatedString(): String = if (isEmpty()) "" else joinToString(",") { it.toString() }

    private fun String.toUUIDList(): List<UUID> = if (isBlank()) emptyList() else split(",").map { UUID.fromString(it) }
}