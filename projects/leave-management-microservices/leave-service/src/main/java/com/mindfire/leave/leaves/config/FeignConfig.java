package com.mindfire.leave.leaves.config;

import com.mindfire.leave.common.filter.RequestIdFilter;
import feign.RequestInterceptor;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

/** Settings for calls to other services. */
@Configuration
public class FeignConfig {

    /**
     * Adds the caller's token and the request id to every Feign call.
     *
     * @return the interceptor
     */
    @Bean
    public RequestInterceptor callerInterceptor() {
        return template -> {
            Jwt token = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            template.header("Authorization", "Bearer " + token.getTokenValue());
            template.header(RequestIdFilter.HEADER, MDC.get(RequestIdFilter.MDC_KEY));
        };
    }
}
