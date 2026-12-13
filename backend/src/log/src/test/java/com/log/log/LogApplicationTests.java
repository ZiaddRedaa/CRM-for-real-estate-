package com.log.log;

import ch.qos.logback.classic.LoggerContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.LoggerFactory;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LogApplicationTests {
    @Test
    void writesCallsAndOutcomesWithoutLoggingValues(@TempDir Path directory) throws Exception {
        Path file = directory.resolve("methods.log");
        try (var context = new SpringApplicationBuilder(ProbeConfig.class)
            .web(WebApplicationType.NONE)
            .logStartupInfo(false)
            .run("--logging.file.name=" + file, "--logging.config=classpath:crm-method-logback.xml")) {
            Probe probe = context.getBean(Probe.class);
            assertThat(probe.echo("private-test-argument")).isEqualTo("private-test-argument");
            assertThatThrownBy(probe::fail).isInstanceOf(IllegalStateException.class);
            LoggerFactory.getLogger("framework.probe").info("private-test-framework-message");
            assertThat(Files.readString(file))
                .contains("Started Probe.echo", "Completed Probe.echo", "Started Probe.fail", "Failed Probe.fail",
                    "IllegalStateException")
                .doesNotContain("private-test-argument", "private-test-exception", "private-test-framework-message");
        } finally {
            ((LoggerContext) LoggerFactory.getILoggerFactory()).stop();
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class ProbeConfig {
        @Bean
        Probe probe() {
            return new Probe();
        }
    }

    @Service
    static class Probe {
        public String echo(String value) {
            return value;
        }

        public void fail() {
            throw new IllegalStateException("private-test-exception");
        }
    }
}
