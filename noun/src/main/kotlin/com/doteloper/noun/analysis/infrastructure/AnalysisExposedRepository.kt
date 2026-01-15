package com.doteloper.noun.analysis.infrastructure

import com.doteloper.noun.analysis.domain.entity.Analysis
import com.doteloper.noun.analysis.domain.repository.AnalysisRepository
import com.doteloper.noun.analysis.infrastructure.entity.AnalysisEntity
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.springframework.stereotype.Repository
import java.util.*

@Repository
class AnalysisExposedRepository(
    private val determinerClient: DeterminerClient,
) : AnalysisRepository {
    override fun calculate(memberId: UUID, message: String): Analysis {
        val determinerResult = determinerClient.getCalculatedResult(message)

        return Analysis(
            id = UUID.randomUUID(),
            memberId = memberId,
            message = message,
            maxSimilarity = determinerResult.maxSimilarity,
            avgSimilarity = determinerResult.avgSimilarity
        )
    }

    override fun save(analysis: Analysis): Analysis {
        if (update(analysis) == 0) {
            AnalysisEntity.insert {
                it[id] = analysis.id
                it[memberId] = analysis.memberId
                it[message] = analysis.message
                it[maxSimilarity] = analysis.maxSimilarity
                it[avgSimilarity] = analysis.avgSimilarity
                it[createdDate] = analysis.createdDate
            }
        }

        return analysis
    }

    private fun update(analysis: Analysis): Int {
        return AnalysisEntity.update({ AnalysisEntity.id eq analysis.id }) {
            it[memberId] = analysis.memberId
            it[message] = analysis.message
            it[maxSimilarity] = analysis.maxSimilarity
            it[avgSimilarity] = analysis.avgSimilarity
            it[createdDate] = analysis.createdDate
        }
    }

    override fun findById(id: UUID): Analysis? {
        return AnalysisEntity.selectAll()
            .where { AnalysisEntity.id eq id }
            .firstOrNull()
            ?.let(::toAnalysis)
    }

    override fun findByIds(ids: List<UUID>): List<Analysis> {
        return AnalysisEntity.selectAll()
            .where { AnalysisEntity.id inList ids }
            .map(::toAnalysis)
    }

    override fun deleteById(id: UUID) {
        AnalysisEntity.deleteWhere { AnalysisEntity.id eq id }
    }

    private fun toAnalysis(result: ResultRow): Analysis {
        return Analysis(
            id = result[AnalysisEntity.id].value,
            memberId = result[AnalysisEntity.memberId],
            message = result[AnalysisEntity.message],
            maxSimilarity = result[AnalysisEntity.maxSimilarity],
            avgSimilarity = result[AnalysisEntity.avgSimilarity],
            createdDate = result[AnalysisEntity.createdDate]
        )
    }
}