package com.doteloper.noun.notification.infrastructure

import com.doteloper.noun.exception.ErrorCode
import com.gipi.noun.exception.CustomException
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class FcmClient(
    @Value("\${noun.fcm.host}") private val host: String,
    @Value("\${noun.fcm.project}") private val project: String,
    private val restClient: RestClient,
) {

    fun sendMessage(fcmRequest: FcmRequest) {
        val authorization = FirebaseTokenUtil.get()

        restClient.post()
            .uri("$host/v1/projects/${project}/messages:send")
            .headers {
                it.set("Authorization", "Bearer $authorization")
                it.set("Content-Type", "application/json")
            }
            .retrieve().toBodilessEntity()
            .let {
                if (it.statusCode != HttpStatus.OK) throw CustomException(ErrorCode.FCM_SERVER_ERROR)
            }
    }

}