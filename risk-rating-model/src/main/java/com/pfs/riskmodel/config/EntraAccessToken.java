package com.pfs.riskmodel.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * Reads the Entra access token stored for the signed-in session.
 */
@Component
public class EntraAccessToken {

    private final OAuth2AuthorizedClientRepository authorizedClientRepository;

    public EntraAccessToken(OAuth2AuthorizedClientRepository authorizedClientRepository) {
        this.authorizedClientRepository = authorizedClientRepository;
    }

    public String bearer(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof OAuth2AuthenticationToken) && request.getUserPrincipal() instanceof OAuth2AuthenticationToken) {
            authentication = (OAuth2AuthenticationToken) request.getUserPrincipal();
        }
        if (!(authentication instanceof OAuth2AuthenticationToken)) {
            throw new IllegalStateException("Entra login is required");
        }
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        // LMS validates the Entra ID token. The access token from openid/profile is not issued for that API.
        if (token.getPrincipal() instanceof OidcUser) {
            return "Bearer " + ((OidcUser) token.getPrincipal()).getIdToken().getTokenValue();
        }
        OAuth2AuthorizedClient client = authorizedClientRepository.loadAuthorizedClient(
                token.getAuthorizedClientRegistrationId(), token, request);
        if (client == null || client.getAccessToken() == null) {
            throw new IllegalStateException("Entra access token is not available");
        }
        return "Bearer " + client.getAccessToken().getTokenValue();
    }
}
