package com.zenncognito.infrastructure.aws

import com.zenncognito.config.CognitoConfig
import com.zenncognito.domain.model.user.Email
import org.springframework.stereotype.Component
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@Component
class SecretHashUtil(
    private val cognitoConfig: CognitoConfig,
) {
    fun calcSecretHash(email: Email): String {
        val message = email.value + cognitoConfig.clientId
        val secretKeySpec = SecretKeySpec(cognitoConfig.clientSecret.toByteArray(Charsets.UTF_8), "HmacSHA256")
        val mac =
            Mac.getInstance("HmacSHA256").apply {
                init(secretKeySpec)
            }
        val hmacBytes = mac.doFinal(message.toByteArray(Charsets.UTF_8))

        return Base64.getEncoder().encodeToString(hmacBytes)
    }
}