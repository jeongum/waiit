package com.doteloper.noun.member.application.dto

data class OnAppMemberLogInCommand(
    val email: String,
    val password: String,
)
