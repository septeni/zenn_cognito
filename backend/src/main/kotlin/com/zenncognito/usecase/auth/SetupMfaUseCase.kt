package com.zenncognito.usecase.auth

import com.zenncognito.config.CognitoConfig
import com.zenncognito.domain.model.user.Email
import com.zenncognito.infrastructure.aws.SecretHashUtil
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Service
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient
import software.amazon.awssdk.services.cognitoidentityprovider.model.ChallengeNameType

@Service
class SetupMfaUseCase(
    private val cognitoIdentityProviderClient: CognitoIdentityProviderClient,
    private val cognitoConfig: CognitoConfig,
    private val secretHashUtil: SecretHashUtil,
) {
    fun setup(
        session: String,
        code: String,
        email: Email,
    ): SetupMfaDto {
        val secretHash = secretHashUtil.calcSecretHash(email)
        val verifiedSession =
            cognitoIdentityProviderClient.verifySoftwareToken {
                it.session(session)
                it.userCode(code)
            }

        val challengeResponse =
            cognitoIdentityProviderClient.adminRespondToAuthChallenge {
                it.clientId(cognitoConfig.clientId)
                it.challengeName(ChallengeNameType.MFA_SETUP)
                it.session(verifiedSession.session())
                it.userPoolId(cognitoConfig.userPoolId)
                it.challengeResponses(mapOf("USERNAME" to email.value, "SECRET_HASH" to secretHash))
            }

        cognitoIdentityProviderClient.setUserMFAPreference { mfa ->
            mfa.accessToken(challengeResponse.authenticationResult().accessToken())
            mfa.softwareTokenMfaSettings {
                it.enabled(true)
                it.preferredMfa(true)
            }
        }

        return SetupMfaDto(
            token = challengeResponse.authenticationResult().idToken(),
            refreshToken = challengeResponse.authenticationResult().refreshToken(),
        )
    }
}

data class SetupMfaDto(
    val token: String,
    val refreshToken: String,
)
