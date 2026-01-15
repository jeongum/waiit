package com.doteloper.noun.member.domain.entity

data class MemberAgreement(
    val serviceUseAgreement: Boolean,
    val privacyPolicyAgreement: Boolean,
    val marketingAgreement: Boolean,
) {
    fun updateMarketingAgreement(marketingAgreement: Boolean): MemberAgreement {
        return this.copy(marketingAgreement = marketingAgreement)
    }

    fun agreeServiceAgreement(): MemberAgreement {
        return this.copy(serviceUseAgreement = true, privacyPolicyAgreement = true)
    }
}