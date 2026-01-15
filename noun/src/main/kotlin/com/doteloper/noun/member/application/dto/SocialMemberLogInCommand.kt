package com.doteloper.noun.member.application.dto

data class SocialMemberLogInCommand(
    val token: String,
    val type: String,
)