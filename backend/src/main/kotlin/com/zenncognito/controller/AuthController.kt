package com.zenncognito.controller

import com.zenncognito.controller.model.ConfirmSignUpRequest
import com.zenncognito.controller.model.SetupMfaRequest
import com.zenncognito.controller.model.SetupMfaResponse
import com.zenncognito.controller.model.SignInRequest
import com.zenncognito.controller.model.SignInResponse
import com.zenncognito.controller.model.SignUpRequest
import com.zenncognito.controller.model.VerifyMfaRequest
import com.zenncognito.controller.model.VerifyMfaResponse
import com.zenncognito.domain.model.user.Email
import com.zenncognito.domain.model.user.UserName
import com.zenncognito.usecase.auth.ConfirmSignUpUseCase
import com.zenncognito.usecase.auth.SetupMfaUseCase
import com.zenncognito.usecase.auth.SignInUseCase
import com.zenncognito.usecase.auth.SignUpUseCase
import com.zenncognito.usecase.auth.VerifyMfaUseCase
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/auth")
class AuthController(
    private val signUpUseCase: SignUpUseCase,
    private val confirmSignUpUseCase: ConfirmSignUpUseCase,
    private val authSignInUseCase: SignInUseCase,
    private val verifyMfaUseCase: VerifyMfaUseCase,
    private val setupMfaUseCase: SetupMfaUseCase,
) {
    @PostMapping("/sign-up")
    fun signUp(
        @RequestBody signUpRequest: SignUpRequest,
    ) = ResponseEntity.ok(signUpUseCase.signUp(Email(signUpRequest.email), UserName(signUpRequest.name), signUpRequest.password))

    @PostMapping("/confirm-sign-up")
    fun confirmSignUp(
        @RequestBody confirmSignUpRequest: ConfirmSignUpRequest,
    ) = ResponseEntity.ok(confirmSignUpUseCase.confirmSignUp(Email(confirmSignUpRequest.email), confirmSignUpRequest.code))

    @PostMapping("/sign-in")
    fun signIn(
        @RequestBody signInRequest: SignInRequest,
    ): ResponseEntity<SignInResponse> {
        val res = authSignInUseCase.signIn(Email(signInRequest.email), signInRequest.password)

        return ResponseEntity.ok(
            SignInResponse(
                session = res.session,
                challenge = res.challenge,
                qrcode = res.qrCodeUri,
            ),
        )
    }

    @PostMapping("/setup-mfa")
    fun setupMfa(
        @RequestBody setupMfaRequest: SetupMfaRequest,
    ) = ResponseEntity.ok(SetupMfaResponse.of(setupMfaUseCase.setup(setupMfaRequest.session, setupMfaRequest.code, Email(setupMfaRequest.email))))

    @PostMapping("/verify-mfa")
    fun verifyMfa(
        @RequestBody verifyMfaRequest: VerifyMfaRequest,
    ) = ResponseEntity.ok(
        VerifyMfaResponse.of(verifyMfaUseCase.verify(verifyMfaRequest.session, Email(verifyMfaRequest.email), verifyMfaRequest.code)),
    )
}
