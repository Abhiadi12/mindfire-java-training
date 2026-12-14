package com.claudelessons.security.attacks;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Every attack from the lesson, written as a test. Run: ./mvnw test
 * Read each test name as a sentence. These are good revision material.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CommonAttacksTest {

    private static final String SQL_INJECTION = "' OR '1'='1";
    private static final String XSS_PAYLOAD = "<script>alert('XSS')</script>";

    @Autowired
    MockMvc mvc;

    // ---------------- Secure by default ----------------

    @Test
    void anonymousUser_isRedirectedToLogin() throws Exception {
        mvc.perform(get("/find").param("name", "AA"))
           .andExpect(status().is3xxRedirection())
           .andExpect(header().string("Location", containsString("/login")));
    }

    // ---------------- CSRF ----------------

    @Test
    @WithMockUser
    void csrf_getTransfer_isNotProtected_soTheAttackWorks() throws Exception {
        mvc.perform(get("/transfer").param("amount", "1000").param("to", "attacker"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("Transferred $1000 to attacker")));
    }

    @Test
    @WithMockUser
    void csrf_postTransfer_withoutToken_isForbidden() throws Exception {
        // what attacker-site/csrf-post-attack.html does: cookie yes, token no
        mvc.perform(post("/transfer").param("amount", "1000").param("to", "attacker"))
           .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void csrf_postTransfer_withToken_succeeds() throws Exception {
        // what our own /transfer-form does
        mvc.perform(post("/transfer").param("amount", "100").param("to", "friend").with(csrf()))
           .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void csrf_ourFormPage_containsHiddenToken() throws Exception {
        mvc.perform(get("/transfer-form"))
           .andExpect(content().string(containsString("name=\"_csrf\"")));
    }

    // ---------------- XSS ----------------

    @Test
    @WithMockUser
    void xss_vulnerablePage_rendersScriptRaw_butSafePageEscapesIt() throws Exception {
        mvc.perform(post("/comment").param("comment", XSS_PAYLOAD).with(csrf()))
           .andExpect(status().is3xxRedirection());

        mvc.perform(get("/xss"))
           .andExpect(content().string(containsString(XSS_PAYLOAD)));          // browser would RUN it

        mvc.perform(get("/xss-safe"))
           .andExpect(content().string(not(containsString(XSS_PAYLOAD))))
           .andExpect(content().string(containsString("&lt;script&gt;")));     // browser SHOWS it as text
    }

    // ---------------- CORS ----------------

    @Test
    @WithMockUser
    void cors_trustedOrigin_getsAllowOriginHeader() throws Exception {
        mvc.perform(get("/api/me").header("Origin", "http://localhost:9090"))
           .andExpect(status().isOk())
           .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:9090"))
           .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    @WithMockUser
    void cors_unknownOrigin_isRejected() throws Exception {
        mvc.perform(get("/api/me").header("Origin", "http://evil.com"))
           .andExpect(status().isForbidden())
           .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    // ---------------- SQL Injection ----------------

    @Test
    @WithMockUser
    void sqli_normalInput_returnsOneUser() throws Exception {
        mvc.perform(get("/find").param("name", "AA"))
           .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @WithMockUser
    void sqli_unsafeQuery_leaksEveryRow() throws Exception {
        mvc.perform(get("/find").param("name", SQL_INJECTION))
           .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @WithMockUser
    void sqli_parameterizedQuery_returnsNothing() throws Exception {
        mvc.perform(get("/find-safe").param("name", SQL_INJECTION))
           .andExpect(jsonPath("$", hasSize(0)));
    }
}
