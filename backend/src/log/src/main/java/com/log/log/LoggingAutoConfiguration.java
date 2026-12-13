package com.log.log;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@AutoConfiguration
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class LoggingAutoConfiguration {
    @Bean
    MethodLoggingAspect methodLoggingAspect() {
        return new MethodLoggingAspect();
    }
}
