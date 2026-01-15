package com.doteloper.noun.group.ui

import com.doteloper.noun.common.BaseResponse
import com.doteloper.noun.common.IdConverter
import com.doteloper.noun.group.application.GroupApplicationService
import com.doteloper.noun.group.application.dto.GroupGetInfoCommand
import com.doteloper.noun.group.ui.dto.*
import com.doteloper.noun.springconfig.security.LoginMember
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import java.util.*


@RestController
@RequestMapping("/group")
class GroupController(
    private val groupApplicationService: GroupApplicationService,
) {
    //그룹원 조회(문자 분석 이력 포함).
    @GetMapping
    fun getGroup(@LoginMember memberId: UUID): BaseResponse<GroupInfoListResponse> {
        //요청자의 친구 리스트 응답
        val myGroupList = groupApplicationService.getAllMyGroupInfo(GroupGetInfoCommand(memberId))
        return BaseResponse(data = GroupInfoListResponse.from(myGroupList))
    }

    //그룹원 등록 요청
    @PostMapping
    @Transactional
    fun addGroupMember(
        @LoginMember memberId: UUID,
        @RequestBody addGroupRequest: AddGroupRequest,
    ): BaseResponse<GroupLinkResponse> {
        //그룹 요청시 요청 송신자-수신자, 수신자-요청자 행 각각 생성.
        val saveResult = groupApplicationService.requestGroup(addGroupRequest.toCommand(memberId))
        return BaseResponse(data = GroupLinkResponse.from(saveResult))
    }

    //그룹상태 업데이트
    @PutMapping("/accept")
    @Transactional
    fun acceptGroup(
        @LoginMember memberId: UUID,
        @RequestBody updateGroupStateRequest: UpdateGroupStateRequest,
    ): BaseResponse<GroupLinkResponse> {
        //그룹 요청시 요청 송신자-수신자, 수신자-요청자 행 각각 생성.
        val saveResult = groupApplicationService.acceptGroup(updateGroupStateRequest.toCommand(memberId))
        return BaseResponse(data = GroupLinkResponse.from(saveResult))
    }

    //그룹 관계 업데이트
    @PutMapping("/relationship")
    @Transactional
    fun updateGroupRelationship(
        @LoginMember memberId: UUID,
        @RequestBody updateGroupRelationshipRequest: UpdateGroupRelationshipRequest,
    ): BaseResponse<GroupLinkResponse.GroupResponse> {
        val updateResult =
            groupApplicationService.updateRelationship(updateGroupRelationshipRequest.toCommand(memberId))
        return BaseResponse(data = GroupLinkResponse.GroupResponse(updateResult))
    }

    //그룹원 삭제
    @DeleteMapping("/{group-member-id}")
    @Transactional
    fun deleteGroupMember(
        @LoginMember memberId: UUID,
        @PathVariable("group-member-id") groupMemberId: String,
    ): BaseResponse<String> {
        //Group테이블 송신자-수신자, 수신자-요청자 행 삭제
        groupApplicationService.deleteByMyIdAndMemberId(memberId, IdConverter.decryptUUID(groupMemberId))
        return BaseResponse()
    }
}