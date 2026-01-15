package com.doteloper.noun.member.ui.dto.request

data class UpdateServiceAgreementRequest(
    val changedServiceUserAgreement: Boolean,
    val changedPrivacyPolicyAgreement: Boolean
)
