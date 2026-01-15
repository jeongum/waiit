package com.doteloper.noun.member.domain.entity

enum class SocialType(val value: String) {
    KAKAO("kakao"), NAVER("naver");

    companion object {
        fun from(value: String): SocialType = SocialType.values().first { it.value == value }
    }

}
