package com.doteloper.noun.member.ui

import com.doteloper.noun.common.BaseResponse
import com.doteloper.noun.common.Const.Header.ACCESS_TOKEN
import com.doteloper.noun.member.application.MemberApplicationService
import com.doteloper.noun.member.application.MemberDeviceApplicationService
import com.doteloper.noun.member.ui.dto.request.SaveFcmTokenRequest
import com.doteloper.noun.member.ui.dto.request.UpdateMarketingAgreementRequest
import com.doteloper.noun.member.ui.dto.request.UpdateNameRequest
import com.doteloper.noun.member.ui.dto.request.UpdatePasswordRequest
import com.doteloper.noun.member.ui.dto.response.MemberInfoResponse
import com.doteloper.noun.member.ui.dto.response.NotificationResponse
import com.doteloper.noun.springconfig.security.LoginMember
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/member")
class MemberController(
    private val memberApplicationService: MemberApplicationService,
    private val memberDeviceApplicationService: MemberDeviceApplicationService,
) {
    @GetMapping("/info")
    fun getMyInfo(@LoginMember memberId: UUID): BaseResponse<MemberInfoResponse> {
        val data = memberApplicationService.getInfo(memberId)
        return BaseResponse(data = MemberInfoResponse.from(data))
    }

    @GetMapping("/notification")
    fun getNotifications(@LoginMember memberId: UUID): BaseResponse<List<NotificationResponse>> {
        val data = memberApplicationService.getNotifications(memberId)
        return BaseResponse(data = data.map { NotificationResponse(it) })
    }

    @DeleteMapping
    fun deleteMyInfo(
        @RequestHeader(ACCESS_TOKEN) accessToken: String,
        @LoginMember memberId: UUID,
    ): BaseResponse<String> {
        memberApplicationService.delete(accessToken, memberId)
        return BaseResponse()
    }

    @PutMapping("/name")
    fun updateName(
        @LoginMember memberId: UUID,
        @RequestBody updateNameRequest: UpdateNameRequest,
    ): BaseResponse<MemberInfoResponse> {
        val data = memberApplicationService.updateName(
            memberId, updateNameRequest.changedName
        )
        return BaseResponse(data = MemberInfoResponse.from(data))
    }

    @PutMapping("/password")
    fun updatePassword(
        @LoginMember memberId: UUID,
        @RequestBody updatePasswordRequest: UpdatePasswordRequest,
    ): BaseResponse<MemberInfoResponse> {
        val data = memberApplicationService.updatePassword(
            memberId, updatePasswordRequest.changedPassword
        )
        return BaseResponse(data = MemberInfoResponse.from(data))
    }

    @PutMapping("/marketing-agreement")
    fun updateMarketingAgreement(
        @LoginMember memberId: UUID,
        @RequestBody updateMarketingAgreement: UpdateMarketingAgreementRequest,
    ): BaseResponse<MemberInfoResponse> {
        val data = memberApplicationService.updateMarketingAgreement(
            memberId, updateMarketingAgreement.changedMarketingAgreement
        )
        return BaseResponse(data = MemberInfoResponse.from(data))
    }

    @PutMapping("/service-agreement")
    fun acceptServiceAgreement(@LoginMember memberId: UUID): BaseResponse<MemberInfoResponse> {
        val data = memberApplicationService.updateServiceAgreement(memberId)
        return BaseResponse(data = MemberInfoResponse.from(data))
    }

    @PostMapping("/fcm-token")
    fun putFcmToken(
        @LoginMember memberId: UUID,
        @RequestBody saveFcmTokenRequest: SaveFcmTokenRequest,
    ): BaseResponse<String> {
        memberDeviceApplicationService.putFcmToken(memberId, saveFcmTokenRequest.fcmToken)
        return BaseResponse()
    }
}