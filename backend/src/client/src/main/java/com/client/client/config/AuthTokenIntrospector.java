package com.client.client.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException;
import org.springframework.security.oauth2.server.resource.introspection.OAuth2IntrospectionException;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

@Component
class AuthTokenIntrospector implements OpaqueTokenIntrospector {
    private final RestClient auth;

    AuthTokenIntrospector(RestClient.Builder builder, @Value("${client.auth.base-url}") String baseUrl) {
        this.auth = builder.clone().baseUrl(baseUrl).build();
    }

    @Override
    public OAuth2AuthenticatedPrincipal introspect(String token) {
        Profile profile;
        try {
            profile = auth.get().uri("/api/users/me")
                .headers(headers -> headers.setBearerAuth(token))
                .retrieve().body(Profile.class);
        } catch (HttpClientErrorException failure) {
            if (failure.getStatusCode() == HttpStatus.UNAUTHORIZED || failure.getStatusCode() == HttpStatus.FORBIDDEN) {
                throw new BadOpaqueTokenException("Invalid credentials");
            }
            throw new OAuth2IntrospectionException("Auth service unavailable", failure);
        } catch (RestClientException failure) {
            throw new OAuth2IntrospectionException("Auth service unavailable", failure);
        }

        if (profile == null || profile.id() <= 0 || !"ACTIVE".equals(profile.status()) || profile.role() == null) {
            throw new BadOpaqueTokenException("Invalid account");
        }

        String authority = switch (profile.role()) {
            case "ADMIN" -> "ROLE_ADMIN";
            case "MANEGARE", "MANAGER" -> "ROLE_MANAGER";
            case "AGENT" -> "ROLE_AGENT";
            default -> throw new BadOpaqueTokenException("Invalid account role");
        };
        String subject = Long.toString(profile.id());
        return new DefaultOAuth2AuthenticatedPrincipal(subject, Map.of("sub", subject),
            List.of(new SimpleGrantedAuthority(authority)));
    }

    private record Profile(long id, String role, String status) {}
}
