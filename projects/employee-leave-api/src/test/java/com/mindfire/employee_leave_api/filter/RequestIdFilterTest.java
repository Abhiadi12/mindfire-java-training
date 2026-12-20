package com.mindfire.employee_leave_api.filter;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link RequestIdFilter}.
 *
 * <p>
 * {@code @WebMvcTest} starts only the web layer (filters, controllers, JSON), no services or
 * database. Filter beans such as {@link RequestIdFilter} are picked up automatically. MockMvc sends
 * fake HTTP requests through the real filter chain without opening a port.
 */
@WebMvcTest(RequestIdFilterTest.MdcEchoController.class)
@Import(RequestIdFilterTest.MdcEchoController.class)
class RequestIdFilterTest {

    private static final String ECHO_URL = "/test/request-id";

    @Autowired
    private MockMvc mockMvc;

    /** Makes sure no test leaves an id behind for the next one. */
    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    /**
     * A safe incoming id is used as is: sent back in the header and visible in the MDC.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void incomingIdIsEchoedBackAndPutInMdc() throws Exception {
        mockMvc.perform(get(ECHO_URL).header(RequestIdFilter.HEADER, "abc-123"))
                .andExpect(status().isOk())
                .andExpect(header().string(RequestIdFilter.HEADER, "abc-123"))
                .andExpect(content().string("abc-123"));
    }

    /**
     * With no header a UUID is made, and the controller sees the same id as the response header.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void missingIdIsGenerated() throws Exception {
        MvcResult result = mockMvc.perform(get(ECHO_URL))
                .andExpect(status().isOk())
                .andReturn();

        String sent = result.getResponse().getHeader(RequestIdFilter.HEADER);
        assertThatCode(() -> UUID.fromString(sent)).doesNotThrowAnyException();
        assertThat(result.getResponse().getContentAsString()).isEqualTo(sent);
    }

    /**
     * An unsafe id (a line break that could fake a log line) is replaced with a new UUID.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void unsafeIdIsReplaced() throws Exception {
        MvcResult result = mockMvc.perform(get(ECHO_URL).header(RequestIdFilter.HEADER, "abc\nFAKE LOG LINE"))
                .andReturn();

        String sent = result.getResponse().getHeader(RequestIdFilter.HEADER);
        assertThat(sent).doesNotContain("FAKE");
        assertThatCode(() -> UUID.fromString(sent)).doesNotThrowAnyException();
    }

    /**
     * An id longer than 64 characters is replaced too.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void tooLongIdIsReplaced() throws Exception {
        String tooLong = "a".repeat(65);

        mockMvc.perform(get(ECHO_URL).header(RequestIdFilter.HEADER, tooLong))
                .andExpect(header().string(RequestIdFilter.HEADER, not(tooLong)));
    }

    /**
     * After the request the id is gone from the MDC, so a reused thread starts clean.
     * MockMvc runs the request on this test's thread, so this checks the filter's {@code finally}.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void mdcIsEmptyAfterRequest() throws Exception {
        mockMvc.perform(get(ECHO_URL).header(RequestIdFilter.HEADER, "abc-123"));

        assertThat(MDC.get(RequestIdFilter.MDC_KEY)).isNull();
    }

    /**
     * Even a URL with no controller (404) gets an id, because the filter runs first.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void unknownUrlStillGetsId() throws Exception {
        mockMvc.perform(get("/no-such-url").header(RequestIdFilter.HEADER, "abc-123"))
                .andExpect(status().isNotFound())
                .andExpect(header().string(RequestIdFilter.HEADER, "abc-123"));
    }

    /**
     * A test-only controller that returns the MDC value it sees while handling the request.
     */
    @RestController
    static class MdcEchoController {

        /**
         * Returns the current request id from the MDC.
         *
         * @return the id the filter put in the MDC
         */
        @GetMapping(ECHO_URL)
        String requestId() {
            return MDC.get(RequestIdFilter.MDC_KEY);
        }
    }
}
