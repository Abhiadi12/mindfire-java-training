package com.mindfire.employee_leave_api.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Gives every request an id, so all log lines of one request can be found together.
 *
 * <p>
 * Takes the caller's {@code X-Request-Id} header if it is safe, otherwise makes a UUID. The id is
 * put in the logging MDC as {@code requestId} for the whole request, sent back in the
 * {@code X-Request-Id} response header, and removed from the MDC at the end, because server
 * threads are reused for other requests.
 *
 * <p>
 * Runs first, before security, so even a rejected request has an id in its logs.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {

    /** The request and response header that carries the id. */
    public static final String HEADER = "X-Request-Id";

    /** The MDC key; the log pattern prints it with {@code %X{requestId}}. */
    public static final String MDC_KEY = "requestId";

    /**
     * Letters, digits, dot, underscore and dash, 1 to 64 characters. Anything else is replaced,
     * so a caller cannot put line breaks or fake text into our logs.
     */
    private static final Pattern SAFE_ID = Pattern.compile("^[A-Za-z0-9._-]{1,64}$");

    /**
     * Sets the id for this request, runs the rest of the chain, then clears the id.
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
        String requestId = resolveId(request.getHeader(HEADER));
        MDC.put(MDC_KEY, requestId);
        response.setHeader(HEADER, requestId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }

    /**
     * Keeps the caller's id if it is safe, otherwise makes a new one.
     *
     * @param incoming the {@code X-Request-Id} header value, may be {@code null}
     * @return the id to use for this request
     */
    private static String resolveId(String incoming) {
        if (incoming != null && SAFE_ID.matcher(incoming).matches()) {
            return incoming;
        }
        return UUID.randomUUID().toString();
    }
}
