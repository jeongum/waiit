package com.doteloper.noun.security.domain

import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.User
import java.util.UUID

class CustomUser(
    val id: UUID,
    userName: String,
    password: String?,
    authorities: Collection<GrantedAuthority>,
) : User(userName, password, authorities)
