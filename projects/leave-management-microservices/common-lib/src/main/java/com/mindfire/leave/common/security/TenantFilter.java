package com.mindfire.leave.common.security;

import com.mindfire.leave.common.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Takes the company from the token. Runs after Spring Security, so the token is already checked. */
@Component
public class TenantFilter extends OncePerRequestFilter {

    /**
     * Sets the company, runs the rest of the request, then clears it.
     *
     * @param request  the incoming request
     * @param response the outgoing response
     * @param chain    the remaining filters and the controller
     * @throws ServletException if a later filter or the controller fails
     * @throws IOException      if reading or writing fails
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication login = SecurityContextHolder.getContext().getAuthentication();
        if (login != null && login.getPrincipal() instanceof Jwt token) {
            boolean isAdmin = "ADMIN".equals(token.getClaimAsString("role"));
            Long tenantId = isAdmin ? TenantContext.ALL_COMPANIES : token.getClaim("tenantId");
            TenantContext.set(tenantId);
        }
        try {
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
