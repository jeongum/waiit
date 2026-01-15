package com.doteloper.noun.member.ui.dto.request

import com.doteloper.noun.member.application.dto.OnAppMemberLogInCommand

data class SignInRequest(
    val email: String,
    val password: String,
) {
    fun toCase(): OnAppMemberLogInCommand = OnAppMemberLogInCommand(
        email = email,
        password = password
    )
}
