package com.zenncognito.usecase.auth

import com.zenncognito.config.CognitoConfig
import com.zenncognito.domain.model.user.Email
import com.zenncognito.infrastructure.aws.SecretHashUtil
import org.springframework.stereotype.Service
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthFlowType
import software.amazon.awssdk.services.cognitoidentityprovider.model.ChallengeNameType
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Service
class SignInUseCase(
    private val cognitoConfig: CognitoConfig,
    private val cognitoIdentityProviderClient: CognitoIdentityProviderClient,
    private val secretHashUtil: SecretHashUtil,
) {
    fun signIn(
        email: Email,
        password: String,
    ): SignInDto {
        val secretHash = secretHashUtil.calcSecretHash(email)
        val authResult =
            cognitoIdentityProviderClient.adminInitiateAuth {
                it.clientId(cognitoConfig.clientId)
                it.userPoolId(cognitoConfig.userPoolId)
                it.authFlow(AuthFlowType.ADMIN_USER_PASSWORD_AUTH)
                it.authParameters(mapOf("USERNAME" to email.value, "PASSWORD" to password, "SECRET_HASH" to secretHash))
            }

        if (authResult.challengeName() == ChallengeNameType.MFA_SETUP) {
            val res = cognitoIdentityProviderClient.associateSoftwareToken { it.session(authResult.session()) }
            val qrCodeUri = generateQRCodeUri(res.secretCode(), email)
            return SignInDto(res.session(), authResult.challengeName(), qrCodeUri)
        }

        return SignInDto(authResult.session(), authResult.challengeName())
    }

    private fun generateQRCodeUri(
        secretCode: String,
        userEmail: Email,
    ): String {
        val accountName = URLEncoder.encode(userEmail.value, StandardCharsets.UTF_8)

        return "otpauth://totp/$accountName?secret=$secretCode&issuer=zenn-cognito"
    }
}

data class SignInDto(
    val session: String,
    val challenge: ChallengeNameType,
    val qrCodeUri: String? = null,
)
