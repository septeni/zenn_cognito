package com.zenncognito.config.security

import com.zenncognito.domain.model.user.Email
import com.zenncognito.domain.model.user.User
import com.zenncognito.domain.model.user.UserRepository
import org.springframework.core.convert.converter.Converter
import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Component

@Component
class CustomJwtAuthenticationConverter(
    private val userRepository: UserRepository
) : Converter<Jwt, AbstractAuthenticationToken> {

    override fun convert(jwt: Jwt): AbstractAuthenticationToken {
        val email = jwt.getClaimAsString("email") // Cognitoのemail claim
        val user = userRepository.find(Email(email))
            ?: throw UsernameNotFoundException("User not found: $email")
        val authorities = emptyList<GrantedAuthority>()


        return CustomAuthenticationToken(jwt,user,authorities)
    }
}

class CustomAuthenticationToken(
    private val jwt: Jwt,
    private val user: User,
    authorities: List<GrantedAuthority>,
) : AbstractAuthenticationToken(authorities) {
    init { super.setAuthenticated(true) }
    override fun getCredentials() = jwt
    override fun getPrincipal() = user
}