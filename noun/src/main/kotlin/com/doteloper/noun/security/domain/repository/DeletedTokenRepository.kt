package com.doteloper.noun.security.domain.repository

interface DeletedTokenRepository {
    fun save(deletedToken: String)
    fun find(deletedToken: String): String?
}