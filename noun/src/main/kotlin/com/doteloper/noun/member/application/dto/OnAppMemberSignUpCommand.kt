package com.doteloper.noun.member.application.dto

data class OnAppMemberSignUpCommand(
    val email: String,
    val password: String,
    val name: String,
    val serviceUseAgreement: Boolean,
    val privacyPolicyAgreement: Boolean,
    val marketingAgreement: Boolean,
)