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
class KakaoUserClient(
    @Value("\${noun.kakao.host}") private val host: String,
    @Value("\${noun.kakao.auth.host}") private val authHost: String,
    @Value("\${noun.kakao.clientId}") private val clientId: String,
    @Value("\${noun.kakao.redirectUri}") private val redirectUri: String,
    private val restClient: RestClient,
) : SocialUserRepository {
    fun getAccessToken(code: String, state: String): String {
        return restClient.post()
            .uri("$authHost/oauth/token")
            .header("Content-type", "application/x-www-form-urlencoded;charset=utf-8")
            .body("grant_type=authorization_code&client_id=$clientId&redirect_uri=$redirectUri&code=$code")
            .retrieve()
            .body(KakaoTokenResponse::class.java)
            ?.accessToken
            ?: throw CustomException(NOT_FOUND_SOCIAL_MEMBER)
    }

    override fun getSocialInfo(token: String): SocialInfo {
        return try{
            restClient.post()
                .uri("$host/v2/user/me")
                .header("Authorization", "Bearer $token")
                .header("Content-type", "application/x-www-form-urlencoded;charset=utf-8")
                .body("property_keys=[\"kakao_account.email\", \"kakao_account.profile\"]")
                .retrieve()
                .body(KakaoApiResponse::class.java)
                ?.toEntity()
                ?: throw CustomException(NOT_FOUND_SOCIAL_MEMBER)
        } catch (e: Exception) {
            println(e)
            throw e
        }
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class KakaoTokenResponse(
    val accessToken: String,
    val tokenType: String?,
    val refreshToken: String?,
    val expiresIn: Int?,
    val refreshTokenExpiresIn: Int?,
)

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class KakaoApiResponse(
    val kakaoAccount: KakaoAccount?,
) {
    data class KakaoAccount(
        val email: String,
        val profile: KakaoProfile,
    ) {
        data class KakaoProfile(
            val nickname: String,
        )
    }

    fun toEntity(): SocialInfo {
        if (kakaoAccount == null) throw CustomException(NOT_FOUND_SOCIAL_MEMBER)
        return SocialInfo(
            kakaoAccount.email,
            kakaoAccount.profile.nickname
        )
    }
}
