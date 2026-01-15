package com.doteloper.noun.member.ui

import com.doteloper.noun.common.BaseResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/validate")
class TokenValidationController {
    @GetMapping
    fun validate(): BaseResponse<Boolean> = BaseResponse(data = true)
}