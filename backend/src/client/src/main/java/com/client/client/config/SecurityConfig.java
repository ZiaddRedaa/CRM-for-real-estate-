package com.client.client.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
class SecurityConfig {
    @Bean
    SecurityFilterChain clientSecurityFilterChain(HttpSecurity http, AuthTokenIntrospector introspector)
            throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(HttpMethod.POST, "/api/clients").hasRole("AGENT")
                .requestMatchers(HttpMethod.GET, "/api/clients", "/api/clients/{id}").hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers(HttpMethod.HEAD, "/internal/clients/{id}").permitAll()
                .anyRequest().denyAll())
            .oauth2ResourceServer(oauth -> oauth.opaqueToken(tokens -> tokens.introspector(introspector)))
            .build();
    }
}
