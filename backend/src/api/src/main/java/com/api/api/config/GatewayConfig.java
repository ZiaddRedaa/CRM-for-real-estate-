package com.api.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException;
import org.springframework.security.oauth2.server.resource.introspection.OAuth2IntrospectionException;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;
import java.util.Map;

@Configuration(proxyBeanMethods = false)
class GatewayConfig {
    @Bean
    SecurityFilterChain gatewaySecurity(HttpSecurity http, OpaqueTokenIntrospector auth) throws Exception {
        return http
            .securityMatcher("/api/properties/**", "/api/deals/**", "/api/interactions",
                "/api/clients/{id}/interactions", "/api/appointments", "/api/appointments/upcoming")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(requests -> requests.anyRequest().authenticated())
            .oauth2ResourceServer(oauth -> oauth.opaqueToken(tokens -> tokens.introspector(auth)))
            .build();
    }

    @Bean
    OpaqueTokenIntrospector authIntrospector(RestClient.Builder builder, LoadBalancerClient loadBalancer) {
        RestClient auth = builder.build();
        return token -> {
            var instance = loadBalancer.choose("auth");
            if (instance == null) {
                throw new OAuth2IntrospectionException("Auth service unavailable");
            }
            Profile profile;
            try {
                profile = auth.get().uri(instance.getUri().resolve("/api/users/me"))
                    .headers(headers -> headers.setBearerAuth(token))
                    .retrieve().body(Profile.class);
            } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden denied) {
                throw new BadOpaqueTokenException("Invalid credentials");
            } catch (RestClientException unavailable) {
                throw new OAuth2IntrospectionException("Auth service unavailable", unavailable);
            }
            if (profile == null || profile.id() <= 0 || !"ACTIVE".equals(profile.status())) {
                throw new BadOpaqueTokenException("Invalid account");
            }
            String id = Long.toString(profile.id());
            return new DefaultOAuth2AuthenticatedPrincipal(id, Map.of("sub", id), List.of());
        };
    }

    @Bean
    FilterRegistrationBean<GatewayRequestLogFilter> gatewayRequestLogs() {
        var filter = new FilterRegistrationBean<>(new GatewayRequestLogFilter());
        filter.setOrder(Ordered.HIGHEST_PRECEDENCE + 1);
        return filter;
    }

    @Bean
    FilterRegistrationBean<CorsFilter> gatewayCors(@Value("${gateway.cors-origins}") List<String> origins) {
        var cors = new CorsConfiguration();
        cors.setAllowedOriginPatterns(origins);
        cors.setAllowedMethods(List.of("GET", "HEAD", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        cors.setExposedHeaders(List.of("Location", "Retry-After"));
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        var filter = new FilterRegistrationBean<>(new CorsFilter(source));
        filter.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return filter;
    }

    private record Profile(long id, String status) {}
}
