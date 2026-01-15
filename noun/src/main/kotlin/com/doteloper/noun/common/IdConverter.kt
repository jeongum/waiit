package com.doteloper.noun.common

import java.util.*
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object IdConverter {

    private val secretKey = "0gifipan-secret0" // 16 characters = 128 bit

    fun encryptUUID(uuid: UUID): String {
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        val secretKeySpec = SecretKeySpec(secretKey.toByteArray(), "AES")
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec)
        val encryptedUUID = cipher.doFinal(uuid.toString().toByteArray())
        return Base64.getUrlEncoder().withoutPadding().encodeToString(encryptedUUID)
    }

    fun decryptUUID(encryptedUUID: String): UUID {
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        val secretKeySpec = SecretKeySpec(secretKey.toByteArray(), "AES")
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec)
        val decryptedUUID = String(cipher.doFinal(Base64.getUrlDecoder().decode(encryptedUUID)))
        return UUID.fromString(decryptedUUID)
    }
}
