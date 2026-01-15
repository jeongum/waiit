package com.doteloper.noun.member.domain.repository

import com.doteloper.noun.member.domain.entity.SocialInfo

interface SocialUserRepository {
    fun getSocialInfo(token: String): SocialInfo
}