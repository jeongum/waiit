package com.doteloper.noun.member.infrastructure

import com.doteloper.noun.exception.ErrorCode.Companion.NOT_FOUND_SOCIAL_MEMBER
import com.doteloper.noun.member.domain.entity.SocialInfo
import com.doteloper.noun.member.domain.repository.SocialUserRepository
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.annotation.JsonNaming
import com.gipi.noun.exception.CustomException
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Repository
import org.springframework.web.client.RestClient

@Repository
class NaverUserClient(
    @Value("\${noun.naver.host}") private val host: String,
    @Value("\${noun.naver.auth.host}") private val authHost: String,
    @Value("\${noun.naver.clientId}") private val clientId: String,
    @Value("\${noun.naver.clientSecret}") private val clientSecret: String,
    private val restClient: RestClient,
) : SocialUserRepository {
    override fun getSocialInfo(token: String): SocialInfo {
        return restClient.get()
            .uri("$host/v1/nid/me")
            .header("Authorization", "Bearer $token")
            .retrieve()
            .body(NaverNidResponse::class.java)
            ?.toEntity()
            ?: throw CustomException(NOT_FOUND_SOCIAL_MEMBER)
    }

    fun getAccessToken(code: String, state: String): String {
        return restClient.get()
            .uri("$authHost/oauth2.0/token?grant_type=authorization_code&client_id=$clientId&client_secret=$clientSecret&code=$code&state=$state")
            .retrieve()
            .body(NaverTokenResponse::class.java)
            ?.accessToken
            ?: throw CustomException(NOT_FOUND_SOCIAL_MEMBER)
    }
}


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class NaverTokenResponse(
    val accessToken: String,
    val refreshToken: String?,
    val tokenType: String?,
    val expiresIn: Int?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class NaverNidResponse(
    val response: NaverUserResponse,
) {
    data class NaverUserResponse(
        val email: String, val nickname: String,
    )

    fun toEntity(): SocialInfo {
        return SocialInfo(response.email, response.nickname)
    }
}
