package com.doteloper.noun.member.domain.domainservice

import com.doteloper.noun.member.domain.entity.SocialInfo
import com.doteloper.noun.member.domain.entity.SocialType
import com.doteloper.noun.member.domain.repository.SocialUserRepository
import com.doteloper.noun.member.infrastructure.KakaoUserClient
import com.doteloper.noun.member.infrastructure.NaverUserClient
import org.springframework.stereotype.Component

@Component
class SocialInfoFactory(
    private val kakaoUserClient: KakaoUserClient,
    private val naverUserClient: NaverUserClient,
) {
    fun get(type: SocialType, inputToken: String): SocialInfo {
        return getRepository(type).getSocialInfo(inputToken)
    }

    private fun getRepository(type: SocialType): SocialUserRepository = when (type) {
        SocialType.KAKAO -> kakaoUserClient
        SocialType.NAVER -> naverUserClient
    }
}