package com.zenncognito.usecase.auth

import com.zenncognito.config.CognitoConfig
import com.zenncognito.domain.model.user.Email
import com.zenncognito.infrastructure.aws.SecretHashUtil
import org.springframework.stereotype.Service
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType
import software.amazon.awssdk.services.cognitoidentityprovider.model.ChallengeNameType

@Service
class VerifyMfaUseCase(
    private val secretHashUtil: SecretHashUtil,
    private val cognitoConfig: CognitoConfig,
    private val cognitoIdentityProviderClient: CognitoIdentityProviderClient,
) {
    fun verify(
        session: String,
        email: Email,
        code: String,
    ): VerifyMfaDto {
        val secretHash = secretHashUtil.calcSecretHash(email)
        val challengeResponses =
            mapOf(
                "USERNAME" to email.value,
                "SOFTWARE_TOKEN_MFA_CODE" to code,
                "SECRET_HASH" to secretHash,
            )

        val response =
            cognitoIdentityProviderClient.adminRespondToAuthChallenge {
                it.clientId(cognitoConfig.clientId)
                it.challengeResponses(challengeResponses)
                it.session(session)
                it.challengeName(ChallengeNameType.SOFTWARE_TOKEN_MFA)
                it.userPoolId(cognitoConfig.userPoolId)
            }

        return VerifyMfaDto(
            token = response.authenticationResult().idToken(),
            refreshToken = response.authenticationResult().refreshToken(),
        )
    }
}

data class VerifyMfaDto(
    val token: String,
    val refreshToken: String,
)
