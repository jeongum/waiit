package com.doteloper.noun.member.domain.entity

import com.google.common.hash.Hashing

object CodeGenerator {
    fun generateInvitationCode(email: String) = Hashing.crc32().hashString(email, Charsets.UTF_8).toString()

    fun generateCertificationCode(number: Int = 999999) = (0..number).random()
        .toString()
        .padStart(number.toString().length, '0')
}