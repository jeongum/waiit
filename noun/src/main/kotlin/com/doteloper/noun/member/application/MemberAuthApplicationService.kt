package com.doteloper.noun.member.application

import com.doteloper.noun.exception.ErrorCode
import com.doteloper.noun.member.application.dto.OnAppMemberLogInCommand
import com.doteloper.noun.member.application.dto.OnAppMemberLogOutCommand
import com.doteloper.noun.member.application.dto.OnAppMemberSignUpCommand
import com.doteloper.noun.member.application.dto.SocialMemberCallbackCommand
import com.doteloper.noun.member.application.dto.SocialMemberLogInCommand
import com.doteloper.noun.member.domain.domainservice.MemberAuthenticator
import com.doteloper.noun.member.domain.domainservice.OnAppMemberFactory
import com.doteloper.noun.member.domain.domainservice.SocialInfoFactory
import com.doteloper.noun.member.domain.domainservice.SocialMemberFactory
import com.doteloper.noun.member.domain.entity.CodeGenerator.generateCertificationCode
import com.doteloper.noun.member.domain.entity.Member
import com.doteloper.noun.member.domain.entity.MemberAgreement
import com.doteloper.noun.member.domain.entity.SocialType
import com.doteloper.noun.member.domain.repository.MemberRepository
import com.doteloper.noun.member.infrastructure.KakaoUserClient
import com.doteloper.noun.member.infrastructure.MailClient
import com.doteloper.noun.member.infrastructure.NaverUserClient
import com.doteloper.noun.security.domain.TokenInfo
import com.doteloper.noun.security.domain.service.TokenDeleter
import com.doteloper.noun.security.domain.service.TokenGenerator
import com.gipi.noun.exception.CustomException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class MemberAuthApplicationService(
    private val onAppMemberFactory: OnAppMemberFactory,
    private val passwordEncoder: PasswordEncoder,
    private val tokenDeleter: TokenDeleter,
    private val memberAuthenticator: MemberAuthenticator,
    private val socialInfoFactory: SocialInfoFactory,
    private val socialMemberFactory: SocialMemberFactory,
    private val tokenGenerator: TokenGenerator,
    private val memberRepository: MemberRepository,
    private val mailClient: MailClient,
    private val naverUserClient: NaverUserClient,
    private val kakaoUserClient: KakaoUserClient,
) {
    fun registerOnAppMember(command: OnAppMemberSignUpCommand) {
        onAppMemberFactory.create(
            email = command.email,
            password = passwordEncoder.encode(command.password),
            name = command.name,
            agreement = MemberAgreement(
                command.serviceUseAgreement,
                command.privacyPolicyAgreement,
                command.marketingAgreement
            )
        )
    }

    fun loginOnAppMember(command: OnAppMemberLogInCommand): TokenInfo {
        val authentication = memberAuthenticator.getEmailPasswordAuthentication(command.email, command.password)
        return tokenGenerator.generateTokenInfo(authentication)
    }

    fun loginSocialMember(command: SocialMemberLogInCommand): TokenInfo {
        val member = getSocialMember(command.type, command.token)
        val authentication = memberAuthenticator.getPreAuthentication(member)
        return tokenGenerator.generateTokenInfo(authentication)
    }

    fun loginSocialMemberByCallback(command: SocialMemberCallbackCommand): TokenInfo {
        val socialType = SocialType.from(command.type)
        val accessToken = when (socialType) {
            SocialType.NAVER -> naverUserClient.getAccessToken(command.code, command.state)
            SocialType.KAKAO -> kakaoUserClient.getAccessToken(command.code, command.state)
        }
        val member = getSocialMember(command.type, accessToken)
        val authentication = memberAuthenticator.getPreAuthentication(member)
        return tokenGenerator.generateTokenInfo(authentication)
    }

    private fun getSocialMember(inputType: String, inputToken: String): Member {
        val socialType = SocialType.from(inputType)
        val socialInfo = socialInfoFactory.get(socialType, inputToken)
        return socialMemberFactory.getOrCreate(socialType, socialInfo)
    }

    fun logout(command: OnAppMemberLogOutCommand) {
        extractToken(command.accessToken).let { tokenDeleter.delete(it, command.memberId) }
    }

    fun verification(email: String): String {
        memberRepository.findByEmail(email)?.let {
            throw CustomException(ErrorCode.ALREADY_EXIST_USER)
        }

        val certificationCode = generateCertificationCode()
        mailClient.sendVerificationCode(email, certificationCode)

        return certificationCode
    }

    private fun extractToken(token: String) = token.substringAfter("Bearer ")
}