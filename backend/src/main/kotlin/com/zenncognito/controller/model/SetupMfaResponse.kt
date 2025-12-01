package com.zenncognito.controller.model

import com.zenncognito.usecase.auth.SetupMfaDto

data class SetupMfaResponse(
    val token: String,
    val refreshToken: String,
) {
    companion object {
        fun of(setupMfaDto: SetupMfaDto): SetupMfaResponse {
            return SetupMfaResponse(setupMfaDto.token, setupMfaDto.refreshToken)
        }
    }
}
