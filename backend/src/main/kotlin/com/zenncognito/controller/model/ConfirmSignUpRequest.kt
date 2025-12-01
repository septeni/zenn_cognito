package com.zenncognito.controller.model

data class ConfirmSignUpRequest(
    val email: String,
    val code: String,
)
