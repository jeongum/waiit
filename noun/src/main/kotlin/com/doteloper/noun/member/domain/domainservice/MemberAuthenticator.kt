package com.doteloper.noun.member.domain.domainservice

import com.doteloper.noun.member.domain.entity.Member
import com.doteloper.noun.security.domain.CustomUser
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken
import org.springframework.stereotype.Service
import java.util.*

@Service
class MemberAuthenticator(
    private val authenticationManagerBuilder: AuthenticationManagerBuilder,
) {
    fun getEmailPasswordAuthentication(email: String, password: String): Authentication {
        val authenticationToken = UsernamePasswordAuthenticationToken(email, password)
        val authentication = authenticationManagerBuilder.`object`.authenticate(authenticationToken)

        return authentication
    }

    fun getPreAuthentication(member: Member): Authentication {
        val authorities = listOf(SimpleGrantedAuthority("ROLE_MEMBER"))
        val principal = CustomUser(UUID.fromString(member.id.toString()), member.email, member.password, authorities)

        // 여기에선 이미 인증된 사용자를 바탕으로 Token을 만들기 때문에, authenticate를 진행할 필요가 없음
        return PreAuthenticatedAuthenticationToken(principal, "", authorities)
    }
}