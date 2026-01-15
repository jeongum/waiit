package com.doteloper.noun.security.infrastructure.entity

import org.jetbrains.exposed.dao.id.UUIDTable

object RefreshTokenEntity: UUIDTable("refresh_token") {
    val  refreshToken = varchar("refresh_token", 255)
}