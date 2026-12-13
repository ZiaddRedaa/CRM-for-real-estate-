package com.api.api.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

final class GatewayRequestLogFilter extends OncePerRequestFilter {
    private static final Logger LOGGER = LoggerFactory.getLogger("com.log.log.http");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long started = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } catch (ServletException | IOException | RuntimeException failure) {
            LOGGER.warn("HTTP {} {} failed in {} ms ({})",
                request.getMethod(), route(request), elapsedMillis(started), failure.getClass().getSimpleName());
            throw failure;
        }
        LOGGER.info("HTTP {} {} -> {} in {} ms",
            request.getMethod(), route(request), response.getStatus(), elapsedMillis(started));
    }

    private static String route(HttpServletRequest request) {
        Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        return pattern == null ? "(no matched route)" : pattern.toString();
    }

    private static long elapsedMillis(long started) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
    }
}
