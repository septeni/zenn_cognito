package com.zenncognito.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class CognitoConfig(
    @Value("\${cognito.clientId}")
    val clientId: String,
    @Value("\${cognito.clientSecret}")
    val clientSecret: String,
    @Value("\${cognito.userPoolId}")
    val userPoolId: String,
)
