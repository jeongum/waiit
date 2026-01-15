package com.doteloper.noun.member.ui.dto.request

import com.doteloper.noun.member.application.dto.OnAppMemberSignUpCommand
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Pattern

data class SingUpRequest(
    @Email val email: String,
    @Pattern(regexp = "(?=.*[0-9])(?=.*[a-zA-Z])(?=.*\\W)(?=\\S+$).{8,16}") val password: String,
    @Pattern(regexp = "^[ㄱ-ㅎ가-힣a-z0-9-_]{2,10}$") val name: String,
    val serviceUseAgreement: Boolean,
    val privacyPolicyAgreement: Boolean,
    val marketingAgreement: Boolean,
) {
    fun toCase(): OnAppMemberSignUpCommand = OnAppMemberSignUpCommand(
        email = email,
        password = password,
        name = name,
        serviceUseAgreement = serviceUseAgreement,
        privacyPolicyAgreement = privacyPolicyAgreement,
        marketingAgreement = marketingAgreement
    )
}
