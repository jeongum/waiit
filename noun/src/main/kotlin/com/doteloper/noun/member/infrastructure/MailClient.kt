package com.doteloper.noun.member.infrastructure

import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Component

@Component
class MailClient(
    private val mailSender: JavaMailSender
) {
    fun sendVerificationCode(email: String, code: String) =
        sendMail(email, VERIFICATION_SUBJECT, verificationContent(code))


    private fun sendMail(email: String, subject: String, content: String) {
        val message = SimpleMailMessage().apply {
            from = "waiittoopen@gmail.com"
            setTo(email)
            setSubject(subject)
            text = content
        }

        mailSender.send(message)
    }

    private val VERIFICATION_SUBJECT = "[waiit] 인증 코드를 입력해주세요."
    private fun verificationContent(code: String) =
        "인증 코드: $code"
}
