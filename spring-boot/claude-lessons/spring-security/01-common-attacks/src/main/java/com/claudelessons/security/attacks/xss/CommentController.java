package com.claudelessons.security.attacks.xss;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Stored XSS demo (the video's TestXSS class).
 *
 * Both pages read the SAME stored comments. The only difference is how the template prints them:
 *   /xss       -> th:utext  (unescaped)  -> a stored <script> RUNS for every visitor  = VULNERABLE
 *   /xss-safe  -> th:text   (escaped)    -> <script> is shown as plain text          = SAFE
 *
 * Note: @Controller (not @RestController) -> the returned String is a VIEW NAME,
 * so "xss" renders templates/xss.html.
 */
@Controller
public class CommentController {

    // A controller is a singleton shared by all request threads. A plain ArrayList (as in the video)
    // is not thread-safe; CopyOnWriteArrayList is. In a real app this would be a DB table.
    private final List<String> comments = new CopyOnWriteArrayList<>();

    @GetMapping("/xss")
    public String showComments(Model model, HttpServletResponse response) {
        addJsReadableCookie(response);
        model.addAttribute("comments", comments);
        return "xss";
    }

    @GetMapping("/xss-safe")
    public String showCommentsSafely(Model model, HttpServletResponse response) {
        addJsReadableCookie(response);
        model.addAttribute("comments", comments);
        return "xss-safe";
    }

    @PostMapping("/comment")
    public String addComment(@RequestParam String comment,
                             @RequestParam(defaultValue = "xss") String from) {
        comments.add(comment);   // stored as-is. We fix XSS on OUTPUT (escaping), not by mangling input.
        // Only redirect to pages we know. Redirecting to any user-given value = "open redirect" bug.
        return "xss-safe".equals(from) ? "redirect:/xss-safe" : "redirect:/xss";
    }

    /**
     * JSESSIONID is HttpOnly (JavaScript can't read it), so the video's document.cookie trick
     * would NOT get the session id on a modern setup. This cookie is deliberately NOT HttpOnly,
     * to stand in for any secret a dev leaves readable by JS (a token in localStorage, etc.).
     */
    private void addJsReadableCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("ui_token", "secret-token-123");
        cookie.setHttpOnly(false);
        cookie.setPath("/");
        response.addCookie(cookie);
    }
}
