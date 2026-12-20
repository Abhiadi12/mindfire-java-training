package com.mindfire.employee_leave_api.dto.response;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Plain unit tests for {@link PageResponse}.
 */
class PageResponseTest {

    /**
     * The page count rounds up: a part-filled last page is still a page.
     * Each CSV row is one run of this test with its own values.
     *
     * @param totalElements items across all pages
     * @param size          items per page
     * @param expectedPages the page count we expect
     */
    @ParameterizedTest(name = "{0} items, {1} per page -> {2} pages")
    @CsvSource({
            "0,   10, 0",
            "1,   10, 1",
            "10,  10, 1",
            "11,  10, 2",
            "95,  20, 5",
            "100, 20, 5",
            "101, 100, 2"
    })
    void totalPagesRoundsUp(long totalElements, int size, int expectedPages) {
        PageResponse<String> page = PageResponse.of(List.of(), 0, size, totalElements);

        assertThat(page.totalPages()).isEqualTo(expectedPages);
    }

    /** The other values are passed through unchanged. */
    @Test
    void keepsContentAndPagingValues() {
        PageResponse<String> page = PageResponse.of(List.of("a", "b"), 3, 2, 8);

        assertThat(page.content()).containsExactly("a", "b");
        assertThat(page.page()).isEqualTo(3);
        assertThat(page.size()).isEqualTo(2);
        assertThat(page.totalElements()).isEqualTo(8);
        assertThat(page.totalPages()).isEqualTo(4);
    }
}
