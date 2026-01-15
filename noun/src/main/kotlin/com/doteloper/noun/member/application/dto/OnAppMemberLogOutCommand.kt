package com.doteloper.noun.member.application.dto

import java.util.*

data class OnAppMemberLogOutCommand(
    val accessToken: String,
    val memberId: UUID,
)
