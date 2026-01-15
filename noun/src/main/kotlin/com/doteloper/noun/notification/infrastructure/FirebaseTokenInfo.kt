package com.doteloper.noun.notification.infrastructure

import com.google.auth.oauth2.GoogleCredentials
import org.springframework.core.io.ClassPathResource

object FirebaseTokenUtil {
    fun get(): String {
        val path = "firebase/waiit-21064-firebase-adminsdk-rqc9b-c4a13bcde4.json"

        val googleCredential = GoogleCredentials.fromStream(ClassPathResource(path).inputStream)
            .createScoped(listOf("https://www.googleapis.com/auth/cloud-platform")).also {
                it.refreshIfExpired()
            }
        return googleCredential.accessToken.tokenValue
    }
}