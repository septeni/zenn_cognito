package com.zenncognito.controller.model

import com.zenncognito.usecase.auth.VerifyMfaDto

data class VerifyMfaResponse(
    val token: String,
    val refreshToken: String,
) {
    companion object {
        fun of(verifyMfaDto: VerifyMfaDto): VerifyMfaResponse = VerifyMfaResponse(verifyMfaDto.token, verifyMfaDto.refreshToken)
    }
}
