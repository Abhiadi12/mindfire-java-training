package com.mindfire.employee_leave_api.dto.response;

import java.util.List;

/**
 * One page of a longer list, with enough information for the client to ask for the next one.
 *
 * @param content       the items on this page
 * @param page          the page number, starting at 0
 * @param size          the maximum number of items per page
 * @param totalElements the number of items across all pages
 * @param totalPages    the number of pages
 * @param <T>           the type of the items
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    /**
     * Builds a page and works out the number of pages.
     *
     * @param content       the items on this page
     * @param page          the page number, starting at 0
     * @param size          the maximum number of items per page
     * @param totalElements the number of items across all pages
     * @param <T>           the type of the items
     * @return the page
     */
    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements) {
        int totalPages = (int) ((totalElements + size - 1) / size);
        return new PageResponse<>(content, page, size, totalElements, totalPages);
    }
}
