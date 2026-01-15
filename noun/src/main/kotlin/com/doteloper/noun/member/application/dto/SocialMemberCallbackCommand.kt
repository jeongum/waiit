package com.doteloper.noun.member.application.dto

data class SocialMemberCallbackCommand(
    val type: String,
    val code: String,
    val state: String,
)