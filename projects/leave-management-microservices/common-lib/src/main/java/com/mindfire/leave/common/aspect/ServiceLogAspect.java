package com.mindfire.leave.common.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/** Logs every service call and how long it took. Never logs the arguments. */
@Slf4j
@Aspect
@Component
public class ServiceLogAspect {

    /**
     * Runs before every method of every class in a {@code service.impl} package.
     *
     * @param joinPoint the method that is about to run
     */
    @Before("execution(* com.mindfire.leave..service.impl.*.*(..))")
    public void logStart(JoinPoint joinPoint) {
        log.debug("{} started", joinPoint.getSignature().toShortString());
    }

    /**
     * Runs around the same methods and measures them, also when they fail.
     *
     * @param joinPoint the method, which we must run ourselves
     * @return what the method returned
     * @throws Throwable whatever the method threw
     */
    @Around("execution(* com.mindfire.leave..service.impl.*.*(..))")
    public Object logTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long millis = (System.nanoTime() - start) / 1_000_000;
            log.info("{} took {} ms", joinPoint.getSignature().toShortString(), millis);
        }
    }
}
