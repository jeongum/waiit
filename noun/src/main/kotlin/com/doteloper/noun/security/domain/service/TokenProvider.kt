package com.doteloper.noun.security.domain.service

import com.doteloper.noun.security.domain.CustomUser
import com.doteloper.noun.security.domain.RefreshToken
import com.doteloper.noun.security.domain.repository.DeletedTokenRepository
import com.doteloper.noun.security.domain.repository.RefreshTokenRepository
import io.jsonwebtoken.Claims
import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import io.jsonwebtoken.security.SignatureException
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component
import java.sql.Timestamp
import java.time.Instant
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.*

@Component
class TokenProvider(
    @Value("\${jwt.secret}") private val secret: String,
    @Value("\${jwt.expiration-minutes}") private val expirationMinutes: Long,
    @Value("\${jwt.refresh-expiration-days}") private val refreshExpirationDays: Long,
    private val deletedTokenRepository: DeletedTokenRepository,
    private val refreshTokenRepository: RefreshTokenRepository,
) {

    private val key by lazy { Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret)) }

    /**
     * 토큰 생성
     */
    fun createAccessToken(authentication: Authentication): String {
        val claims: Map<String, Any> = mapOf(
            "auth" to authentication.authorities.joinToString(",", transform = GrantedAuthority::getAuthority),
            "userId" to (authentication.principal as CustomUser).id
        )

        return try { createToken(
            Date.from(Instant.now().plus(expirationMinutes, ChronoUnit.HOURS)), authentication.name, claims
        ) } catch (e: Exception) {
            println(e.message)
            throw e
        }
    }

    /**
     * 리프레시 토큰 생성
     */
    fun createRefreshToken(authentication: Authentication): String =
        createToken(Date.from(Instant.now().plus(refreshExpirationDays, ChronoUnit.DAYS))).also {
            updateOrSaveRefreshToken((authentication.principal as CustomUser).id, it)
        }

    /**
     * Refresh Token Validation 및 Authentication 반환
     */
    fun validateRefreshToken(prevAccessToken: String, refreshToken: String): Authentication = try {
        // Token Validation -> check expired
        try {
            getClaimsWithValidation(refreshToken)
        } catch (e: ExpiredJwtException) {
            refreshTokenRepository.deleteByToken(refreshToken)
            throw e
        }

        // User - Token Match Validation
        val oldTokenClaims = try {
            getClaimsWithValidation(prevAccessToken)
        } catch (e: ExpiredJwtException) {
            e.claims
        }

        val userId = oldTokenClaims["userId"] as String? ?: throw SignatureException("권한 정보가 없습니다.")
        refreshTokenRepository.findByMemberId(UUID.fromString(userId))?.takeIf {
            it.validateRefreshToken(refreshToken)
        } ?: throw ExpiredJwtException(null, null, "Refresh token is expired.")

        getAuthentication(oldTokenClaims)
    } catch (e: ExpiredJwtException) {
        throw ExpiredJwtException(null, null, "refresh token is expired")
    }

    /**
     * 토큰에서 인증 정보 조회
     */
    fun getAuthentication(token: String): Authentication {
        deletedTokenRepository.find(token)
            ?.let { throw ExpiredJwtException(null, null, "access token is not available") }
        val claims: Claims = getClaimsWithValidation(token)
        return getAuthentication(claims)
    }

    private fun getAuthentication(claims: Claims): Authentication {
        val auth = claims["auth"] ?: throw SignatureException("권한 정보가 없습니다.")
        val userId = claims["userId"] ?: throw SignatureException("권한 정보가 없습니다.")

        val authorities: Collection<GrantedAuthority> = (auth as String).split(",").map { SimpleGrantedAuthority(it) }

        val principal: UserDetails = CustomUser(UUID.fromString(userId.toString()), claims.subject, "", authorities)

        return UsernamePasswordAuthenticationToken(principal, "", authorities)
    }

    private fun createToken(expiration: Date, subject: String? = null, claim: Map<String, Any>? = null): String =
        Jwts.builder().setIssuedAt(Timestamp.valueOf(LocalDateTime.now())).setExpiration(expiration).apply {
            subject?.let {
                setSubject(subject)
            }
            claim?.map { (key, value) ->
                claim(key, value)
            }
        }.signWith(key, SignatureAlgorithm.HS256).compact()

    private fun getClaimsWithValidation(token: String): Claims =
        Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).body

    private fun updateOrSaveRefreshToken(memberId: UUID, refreshToken: String) {
        val newRToken = refreshTokenRepository.findByMemberId(memberId)
            ?.updateRefreshToken(refreshToken)
            ?: RefreshToken(memberId, refreshToken)

        refreshTokenRepository.save(newRToken)
    }
}
