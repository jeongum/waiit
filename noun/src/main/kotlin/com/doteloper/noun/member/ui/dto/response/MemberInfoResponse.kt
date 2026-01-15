package com.doteloper.noun.member.ui.dto.response

import com.doteloper.noun.common.IdConverter
import com.doteloper.noun.member.domain.entity.Member

data class MemberInfoResponse (
    val userId: String,
    val email: String,
    val name: String,
    val invitationCode: String,
    val serviceUseAgreement: Boolean,
    val privacyPolicyAgreement: Boolean,
    val marketingAgreement: Boolean,
) {
    companion object {
        fun from(member: Member): MemberInfoResponse = MemberInfoResponse(
            userId = IdConverter.encryptUUID(member.id),
            email = member.email,
            name = member.name,
            invitationCode = member.invitationCode,
            serviceUseAgreement = member.agreement.serviceUseAgreement,
            privacyPolicyAgreement = member.agreement.privacyPolicyAgreement,
            marketingAgreement = member.agreement.marketingAgreement,
        )
    }
}
