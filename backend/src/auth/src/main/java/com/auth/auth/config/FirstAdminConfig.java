package com.auth.auth.config;

import com.auth.auth.dto.CreateUserRequest;
import com.auth.auth.entity.Role;
import com.auth.auth.service.AdminService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration(proxyBeanMethods = false)
public class FirstAdminConfig {
    @Bean
    @ConditionalOnProperty(name = "auth.bootstrap-admin.enabled", havingValue = "true")
    ApplicationRunner bootstrapFirstAdmin(AdminService service, Environment environment) {
        return arguments -> service.bootstrapFirstAdmin(new CreateUserRequest(
            environment.getProperty("auth.bootstrap-admin.name"),
            environment.getProperty("auth.bootstrap-admin.email"),
            environment.getProperty("auth.bootstrap-admin.phone"),
            environment.getProperty("auth.bootstrap-admin.password"),
            Role.ADMIN
        ));
    }
}
