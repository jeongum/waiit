package com.doteloper.noun.member.ui.dto.response

import java.time.LocalDateTime

data class VerificationResponse(
    val code: String,
    val expireDateTime: LocalDateTime = LocalDateTime.now().plusMinutes(5)
)
