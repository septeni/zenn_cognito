package com.zenncognito.usecase.auth

import com.zenncognito.config.CognitoConfig
import com.zenncognito.domain.exception.UserAlreadyExistsException
import com.zenncognito.domain.model.user.Email
import com.zenncognito.domain.model.user.UserName
import com.zenncognito.domain.model.user.UserRepository
import com.zenncognito.infrastructure.aws.SecretHashUtil
import org.springframework.stereotype.Service
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserStatusType
import software.amazon.awssdk.services.cognitoidentityprovider.model.UsernameExistsException

@Service
class SignUpUseCase(
    private val cognitoConfig: CognitoConfig,
    private val cognitoIdentityProviderClient: CognitoIdentityProviderClient,
    private val secretHashUtil: SecretHashUtil,
    private val userRepository: UserRepository,
) {
    fun signUp(
        email: Email,
        name: UserName,
        password: String,
    ) {
        val user = userRepository.find(email)
        if(user != null) throw UserAlreadyExistsException("既に存在しているユーザーです")

        try {
            cognitoSignUp(email, name, password)
        } catch (e: UsernameExistsException) {
            cognitoIdentityProviderClient.adminDeleteUser {
                it.userPoolId(cognitoConfig.userPoolId).username(email.value)
            }
            cognitoSignUp(email, name, password)
        }
    }

    private fun cognitoSignUp(
        email: Email,
        name: UserName,
        password: String,
    ) {
        val attributes =
            AttributeType
                .builder()
                .name("name")
                .value(name.value)
                .build()
        cognitoIdentityProviderClient.signUp {
            it.clientId(cognitoConfig.clientId)
            it.secretHash(secretHashUtil.calcSecretHash(email))
            it.userAttributes(attributes)
            it.username(email.value)
            it.password(password)
        }
    }
}
