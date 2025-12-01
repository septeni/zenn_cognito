package com.zenncognito.controller.model

import software.amazon.awssdk.services.cognitoidentityprovider.model.ChallengeNameType

data class SignInResponse(
    val session: String,
    val challenge: ChallengeNameType,
    val qrcode: String?,
)
