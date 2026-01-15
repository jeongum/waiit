package com.doteloper.noun.member.ui.dto.request

data class SocialLoginCallbackRequest(
    val code: String,
    val state: String?,
)
