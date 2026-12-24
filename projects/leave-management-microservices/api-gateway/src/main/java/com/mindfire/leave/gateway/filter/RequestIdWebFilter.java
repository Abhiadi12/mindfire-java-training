package com.mindfire.leave.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Gives every request an id at the entrance and passes it on, so one request can be followed
 * through the logs of all services.
 *
 * <p>
 * This is the reactive version of {@code RequestIdFilter} in {@code common-lib}. That one needs
 * the servlet API, which the gateway does not have.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdWebFilter implements WebFilter {

    /** The request and response header that carries the id. */
    private static final String HEADER = "X-Request-Id";

    /** The MDC key; the log pattern prints it with {@code %X{requestId}}. */
    private static final String MDC_KEY = "requestId";

    /** Same rule as in {@code common-lib}: a caller cannot put line breaks into our logs. */
    private static final Pattern SAFE_ID = Pattern.compile("^[A-Za-z0-9._-]{1,64}$");

    /**
     * Puts the id on the request that goes to the service. Just before the answer is sent, sets
     * the id on it and writes one log line.
     *
     * @param exchange the request and its response
     * @param chain    the remaining filters and the routing
     * @return completes when the request is done
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String requestId = resolveId(exchange.getRequest().getHeaders().getFirst(HEADER));
        long start = System.nanoTime();

        ServerHttpRequest request = exchange.getRequest().mutate()
                .headers(headers -> headers.set(HEADER, requestId))
                .build();
        ServerHttpResponse response = exchange.getResponse();
        response.beforeCommit(() -> Mono.fromRunnable(() -> {
            response.getHeaders().set(HEADER, requestId);
            logRequest(request, response, requestId, start);
        }));

        return chain.filter(exchange.mutate().request(request).build());
    }

    /**
     * Writes one line with the method, path, status and time. Only the path is logged, because the
     * query string can hold personal data.
     *
     * <p>
     * The id is in the MDC only while this line is written. The gateway's few threads switch
     * between requests, so an id left there would show up on another request's lines.
     *
     * @param request   the incoming request
     * @param response  the response about to be sent
     * @param requestId the id of this request
     * @param start     when the request came in, from {@link System#nanoTime()}
     */
    private static void logRequest(ServerHttpRequest request, ServerHttpResponse response, String requestId,
            long start) {
        long tookMs = (System.nanoTime() - start) / 1_000_000;
        try (MDC.MDCCloseable ignored = MDC.putCloseable(MDC_KEY, requestId)) {
            log.info("{} {} -> {} in {} ms", request.getMethod(), request.getURI().getRawPath(),
                    response.getStatusCode(), tookMs);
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
