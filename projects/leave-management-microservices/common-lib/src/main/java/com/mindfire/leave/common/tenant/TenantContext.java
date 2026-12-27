package com.mindfire.leave.common.tenant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Remembers which company (tenant) the current thread is working for.
 *
 * <p>
 * Whoever sets the tenant must call {@link #clear()} in a {@code finally} block, because server
 * threads are reused and the next request may belong to another company.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TenantContext {

    /** Used for an admin, who may see every company. */
    public static final Long ALL_COMPANIES = -1L;

    private static final ThreadLocal<Long> CURRENT = new ThreadLocal<>();

    /**
     * Sets the company for this thread.
     *
     * @param tenantId the id of the company
     */
    public static void set(Long tenantId) {
        CURRENT.set(tenantId);
    }

    /**
     * Gives the company of this thread.
     *
     * @return the id of the company, or {@code null} if none is set
     */
    public static Long get() {
        return CURRENT.get();
    }

    /** Forgets the company of this thread. */
    public static void clear() {
        CURRENT.remove();
    }
}
