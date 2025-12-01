package com.zenncognito.controller.model

data class VerifyMfaRequest(
    val session: String,
    val code: String,
    val email: String,
)
