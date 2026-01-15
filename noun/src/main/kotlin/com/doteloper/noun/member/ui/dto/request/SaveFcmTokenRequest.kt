package com.doteloper.noun.member.ui.dto.request

data class SaveFcmTokenRequest(
    val fcmToken: String,
    val deviceName: String
)
