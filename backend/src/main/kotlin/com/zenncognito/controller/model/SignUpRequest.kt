package com.zenncognito.controller.model

data class SignUpRequest(
    val email: String,
    val name: String,
    val password: String,
)
