package com.claudelessons.security.attacks.csrf;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * CSRF demo.
 *
 * VULNERABLE: GET /transfer?amount=..&to=..   (exactly the video's endpoint)
 *   - Changes state (moves money) on a GET.
 *   - Spring Security's CSRF filter IGNORES GET, so even with CSRF protection ON,
 *     attacker-site/csrf-get-attack.html succeeds. The CSRF token can't save a GET.
 *
 * SAFE: POST /transfer   (submitted from /transfer-form, which carries the hidden _csrf token)
 *   - attacker-site/csrf-post-attack.html tries the same thing with POST -> 403 Forbidden,
 *     because the attacker's page cannot know the token.
 *
 * Lesson: CSRF protection = (1) never change state on GET  +  (2) CSRF token on POST/PUT/PATCH/DELETE.
 */
@Controller
public class TransferController {

    @GetMapping("/")
    @ResponseBody
    public String hello() {
        return "hello - you are logged in. Try /transfer-form, /xss, /xss-safe, /find?name=AA";
    }

    // ---------------- VULNERABLE ----------------
    @GetMapping("/transfer")
    @ResponseBody
    public String transferMoneyViaGet(@RequestParam String amount, @RequestParam String to) {
        System.out.println("[CSRF] GET transfer executed: $" + amount + " -> " + to);
        return "Transferred $" + amount + " to " + to + "  (via GET - unprotected!)";
    }

    // ---------------- SAFE ----------------
    @GetMapping("/transfer-form")
    public String transferForm() {
        return "transfer-form";   // templates/transfer-form.html (Thymeleaf injects the _csrf hidden field)
    }

    @PostMapping("/transfer")
    @ResponseBody
    public String transferMoneyViaPost(@RequestParam String amount, @RequestParam String to) {
        // We only reach here if CsrfFilter validated the _csrf token. Otherwise -> 403.
        System.out.println("[CSRF] POST transfer executed: $" + amount + " -> " + to);
        return "Transferred $" + amount + " to " + to + "  (via POST with valid CSRF token)";
    }
}
