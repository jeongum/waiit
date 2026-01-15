package com.doteloper.noun.analysis.ui

import com.doteloper.noun.analysis.application.AnalysisApplicationService
import com.doteloper.noun.analysis.ui.dto.AnalysisHistoryResponse
import com.doteloper.noun.analysis.ui.dto.AnalysisRequest
import com.doteloper.noun.analysis.ui.dto.AnalysisResponse
import com.doteloper.noun.common.BaseResponse
import com.doteloper.noun.common.IdConverter
import com.doteloper.noun.springconfig.security.LoginMember
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/analysis")
class AnalysisController(
    private val analysisService: AnalysisApplicationService,
) {
    @GetMapping("/available-count")
    fun getAvailableCount(
        @LoginMember memberId: UUID,
    ): BaseResponse<Int> {
        val availableCount = analysisService.getAvailableCount(memberId)
        return BaseResponse(data = availableCount)
    }

    @PostMapping("/result")
    fun getAnalysisResult(
        @LoginMember memberId: UUID,
        @RequestBody analysisRequest: AnalysisRequest,
    ): BaseResponse<AnalysisResponse> {
        val analysis = analysisService.calculateAnalysis(memberId, analysisRequest.message)
        return BaseResponse(
            data = AnalysisResponse(
                maxSimilarity = analysis.maxSimilarity, avgSimilarity = analysis.avgSimilarity
            )
        )
    }

    @GetMapping("/histories/{member-id}")
    fun getAnalysisHistories(
        @PathVariable("member-id") memberId: String,
    ): BaseResponse<AnalysisHistoryResponse> {
        val histories = analysisService.getAnalysisHistories(IdConverter.decryptUUID(memberId))
        return BaseResponse(data = AnalysisHistoryResponse.from(histories))
    }

    @DeleteMapping("/histories/{history-id}")
    fun deleteAnalysisHistories(
        @LoginMember memberId: UUID,
        @PathVariable("history-id") historyId: String,
    ): BaseResponse<AnalysisHistoryResponse> {
        analysisService.deleteAnalysisHistory(memberId, IdConverter.decryptUUID(historyId))
        return BaseResponse()
    }
}