package com.zenncognito.controller.model

data class SetupMfaRequest(
    val session: String,
    val code: String,
    val email: String,
)
