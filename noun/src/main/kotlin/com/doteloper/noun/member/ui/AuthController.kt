package com.doteloper.noun.member.ui

import com.doteloper.noun.common.BaseResponse
import com.doteloper.noun.common.Const.Header.ACCESS_TOKEN
import com.doteloper.noun.common.Const.Header.SOCIAL_TOKEN
import com.doteloper.noun.common.CookieUtils
import com.doteloper.noun.member.application.MemberAuthApplicationService
import com.doteloper.noun.member.application.dto.OnAppMemberLogOutCommand
import com.doteloper.noun.member.application.dto.SocialMemberCallbackCommand
import com.doteloper.noun.member.application.dto.SocialMemberLogInCommand
import com.doteloper.noun.member.ui.dto.request.SignInRequest
import com.doteloper.noun.member.ui.dto.request.SingUpRequest
import com.doteloper.noun.member.ui.dto.request.SocialLoginCallbackRequest
import com.doteloper.noun.member.ui.dto.request.VerificationRequest
import com.doteloper.noun.member.ui.dto.response.TokenResponse
import com.doteloper.noun.member.ui.dto.response.VerificationResponse
import com.doteloper.noun.security.domain.TokenInfo
import com.doteloper.noun.springconfig.security.LoginMember
import jakarta.servlet.http.HttpServletResponse
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/auth")
class AuthController(
    private val memberAuthApplicationService: MemberAuthApplicationService,
) {
    @PostMapping("/sign-up")
    fun singUp(@RequestBody singUpRequest: SingUpRequest): BaseResponse<String> {
        memberAuthApplicationService.registerOnAppMember(singUpRequest.toCase())
        return BaseResponse()
    }

    @PostMapping("/sign-in")
    fun login(@RequestBody signInRequest: SignInRequest, response: HttpServletResponse): BaseResponse<TokenResponse> {
        val data = memberAuthApplicationService.loginOnAppMember(signInRequest.toCase())

        // 쿠키에 토큰 저장
        CookieUtils.addTokenCookies(
            response = response,
            accessToken = data.accessToken,
            refreshToken = data.refreshToken
        )

        return BaseResponse(data = TokenResponse.from(data))
    }

    @GetMapping("/sns/{type}")
    fun loginSocialUser(
        // TODO CHANGE(noti Cl)
        @RequestHeader(SOCIAL_TOKEN) token: String, @PathVariable("type") type: String,
        response: HttpServletResponse,
    ): BaseResponse<TokenResponse> {
        val data = memberAuthApplicationService.loginSocialMember(SocialMemberLogInCommand(token, type))

        // 쿠키에 토큰 저장
        CookieUtils.addTokenCookies(
            response = response,
            accessToken = data.accessToken,
            refreshToken = data.refreshToken
        )

        return BaseResponse(data = TokenResponse.from(data))
    }

    @PostMapping("/{type}/callback")
    fun loginSocialCallback(
        @PathVariable type: String,
        @RequestBody request: SocialLoginCallbackRequest,
        response: HttpServletResponse,
    ): BaseResponse<TokenResponse> {
        val data = memberAuthApplicationService.loginSocialMemberByCallback(
            SocialMemberCallbackCommand(type = type, code = request.code, state = request.state ?: "")
        )

        // 쿠키에 토큰 저장
        CookieUtils.addTokenCookies(
            response = response,
            accessToken = data.accessToken,
            refreshToken = data.refreshToken
        )

        return BaseResponse(data = TokenResponse.from(data))
    }

    @DeleteMapping("/sign-out")
    fun logout(
        @RequestHeader(ACCESS_TOKEN, required = false) accessToken: String?,
        @LoginMember memberId: UUID,
        response: HttpServletResponse,
    ): BaseResponse<TokenInfo> {
        if (accessToken != null) {
            memberAuthApplicationService.logout(OnAppMemberLogOutCommand(accessToken, memberId))
        }

        // 쿠키 삭제
        CookieUtils.clearTokenCookies(response)

        return BaseResponse()
    }


    @PostMapping("/verification")
    fun validateEmail(@RequestBody verificationRequest: VerificationRequest): BaseResponse<VerificationResponse> {
        val result = memberAuthApplicationService.verification(verificationRequest.email)
        return BaseResponse(data = VerificationResponse(result))
    }
}