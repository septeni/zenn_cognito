package com.zenncognito.usecase.auth

import com.zenncognito.config.CognitoConfig
import com.zenncognito.domain.model.user.Email
import com.zenncognito.domain.model.user.User
import com.zenncognito.domain.model.user.UserName
import com.zenncognito.domain.model.user.UserRepository
import com.zenncognito.infrastructure.aws.SecretHashUtil
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient

@Service
class ConfirmSignUpUseCase(
    private val cognitoConfig: CognitoConfig,
    private val cognitoIdentityProviderClient: CognitoIdentityProviderClient,
    private val secretHashUtil: SecretHashUtil,
    private val userRepository: UserRepository,
) {

    fun confirmSignUp(
        email: Email,
        code: String,
    ) {
        cognitoIdentityProviderClient.confirmSignUp {
            it.clientId(cognitoConfig.clientId)
            it.secretHash(secretHashUtil.calcSecretHash(email))
            it.username(email.value)
            it.confirmationCode(code)
        }

        val cognitoUser = cognitoIdentityProviderClient.adminGetUser {
            it.userPoolId(cognitoConfig.userPoolId).username(email.value)
        }
        val name = cognitoUser.userAttributes().find { it.name() == "name" }?.value() ?: "unnamed"

        val user = User.create(email, UserName(name))
        userRepository.create(user)
    }
}
