package com.doteloper.noun.member.application

import com.doteloper.noun.member.domain.entity.Member
import com.doteloper.noun.member.domain.repository.MemberRepository
import com.doteloper.noun.security.domain.CustomUser
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class CustomUserDetailsService(
    private val memberRepository: MemberRepository,
) : UserDetailsService {
    override fun loadUserByUsername(email: String?): UserDetails {
        if (email == null) throw UsernameNotFoundException("No User Info")
        val member = memberRepository.findByEmail(email) ?: throw UsernameNotFoundException("No User Info")

        return createUserDetails(member)
    }

    private fun createUserDetails(member: Member): UserDetails =
        CustomUser(
            member.id,
            member.email,
            member.password,
            listOf(SimpleGrantedAuthority("ROLE_MEMBER"))
        )
}
