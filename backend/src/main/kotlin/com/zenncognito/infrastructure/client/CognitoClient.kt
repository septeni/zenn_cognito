package com.zenncognito.infrastructure.client

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient

@Configuration
class CognitoClient {
    @Bean
    fun cognitoIdentityProviderClient() =
        CognitoIdentityProviderClient
            .builder()
            .region(Region.AP_NORTHEAST_1)
            .build() as CognitoIdentityProviderClient
}