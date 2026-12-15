package com.pfs.riskmodel.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.ClientRegistrations;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;

/**
 * Microsoft Entra sign-in. Group permissions are not mapped.
 */
@Configuration
public class EntraClientConfig {

    @Bean
    public ClientRegistrationRepository clientRegistrationRepository(
            @Value("${app.entra.client-id}") String clientId,
            @Value("${app.entra.client-secret}") String clientSecret,
            @Value("${app.entra.redirect-uri}") String redirectUri,
            @Value("${app.entra.issuer-uri}") String issuerUri) {
        ClientRegistration azure = ClientRegistrations.fromOidcIssuerLocation(issuerUri)
                .registrationId("azure")
                .clientId(clientId)
                .clientSecret(clientSecret)
                .redirectUriTemplate(redirectUri)
                .scope("openid", "profile", "offline_access")
                .clientName("Microsoft Entra")
                .build();
        return new InMemoryClientRegistrationRepository(azure);
    }

    @Bean
    public OAuth2AuthorizedClientRepository authorizedClientRepository() {
        return new HttpSessionOAuth2AuthorizedClientRepository();
    }
}
