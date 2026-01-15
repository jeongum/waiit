package com.doteloper.noun.analysis.infrastructure

import com.doteloper.noun.exception.ErrorCode.Companion.DETERMINER_SERVER_ERROR
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.annotation.JsonNaming
import com.gipi.noun.exception.CustomException
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class DeterminerClient(
    @Value("\${noun.determiner.host}") private val host: String,
    private val restClient: RestClient,
) {
    fun getCalculatedResult(userMessage: String): DeterminerCalculateResponse {
        return restClient.post()
            .uri("$host/api/analysis/calculate")
            .body(DeterminerCalculateRequest(userMessage))
            .retrieve()
            .body(DeterminerCalculateResponse::class.java)
            ?: throw CustomException(DETERMINER_SERVER_ERROR)
    }
}

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class DeterminerCalculateRequest(
    val userMessage: String,
)


@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
@JsonIgnoreProperties(ignoreUnknown = true)
data class DeterminerCalculateResponse(
    val avgSimilarity: Double,
    val maxSimilarity: Double,
)

