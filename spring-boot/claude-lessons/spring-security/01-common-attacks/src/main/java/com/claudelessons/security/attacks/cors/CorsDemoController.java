package com.claudelessons.security.attacks.cors;

import java.security.Principal;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CORS demo. Called with fetch() from attacker-site/cors-test.html:
 *   served from http://localhost:9090 -> allowed origin  -> JS can read the JSON
 *   served from http://localhost:9091 -> NOT allowed      -> Spring's CorsFilter answers 403 before this
 *                                                            method runs, and the browser blocks JS from reading it
 *
 * Two layers:
 *   1. Browser: won't let JS from another origin READ the response unless Access-Control-Allow-Origin says so.
 *   2. Spring:  a request carrying an Origin header that isn't allowed gets 403 ("Invalid CORS request").
 *
 * Why CORS is NOT CSRF protection: clicking a link or a top-level navigation (the CSRF GET attack)
 * doesn't send an Origin header, so it isn't a "CORS request" at all and CORS never gets involved.
 */
@RestController
public class CorsDemoController {

    @GetMapping("/api/me")
    public Map<String, String> me(Principal principal) {
        System.out.println("[CORS] /api/me was called (by " + principal.getName() + ")");
        return Map.of("user", principal.getName(), "secret", "only trusted frontends may read this");
    }
}
