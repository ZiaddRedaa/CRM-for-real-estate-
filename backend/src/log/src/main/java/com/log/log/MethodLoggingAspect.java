package com.log.log;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import java.util.concurrent.TimeUnit;

@Aspect
@Order(Ordered.LOWEST_PRECEDENCE - 1)
public class MethodLoggingAspect {
    private static final Logger logger = LoggerFactory.getLogger(MethodLoggingAspect.class);

    @Around("""
        (
            (within(com.auth.auth..*) || within(com.client.client..*) || within(com.example.property..*)
                || within(deal..*) || within(interaction..*) || within(com.api.api..*) || within(com.log.log..*))
            && (@within(org.springframework.stereotype.Service) || @within(org.springframework.stereotype.Component)
                || @within(org.springframework.web.bind.annotation.RestController)
                || @within(org.springframework.web.bind.annotation.RestControllerAdvice))
            || bean(*Repository) || bean(repository)
        ) && !execution(* java.lang.Object.*(..))
        """)
    public Object logCall(ProceedingJoinPoint call) throws Throwable {
        String method = call.getSignature().getDeclaringType().getSimpleName()
            + "." + call.getSignature().getName();
        long started = System.nanoTime();
        logger.info("Started {}", method);
        try {
            Object result = call.proceed();
            logger.info("Completed {} in {} ms", method, elapsedMillis(started));
            return result;
        } catch (Throwable failure) {
            logger.warn("Failed {} in {} ms ({})", method, elapsedMillis(started), failure.getClass().getSimpleName());
            throw failure;
        }
    }

    private static long elapsedMillis(long started) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
    }
}
