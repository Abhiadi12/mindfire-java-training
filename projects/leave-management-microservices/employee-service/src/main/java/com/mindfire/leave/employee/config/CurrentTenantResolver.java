package com.mindfire.leave.employee.config;

import com.mindfire.leave.common.tenant.TenantContext;
import org.hibernate.cfg.MultiTenancySettings;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Tells Hibernate which company the current thread works for. Hibernate uses the answer for every
 * entity field marked with {@code @TenantId}.
 */
@Component
public class CurrentTenantResolver implements CurrentTenantIdentifierResolver<Long>, HibernatePropertiesCustomizer {

    /** Used when no company is set. No company has this id, so nothing is found or saved. */
    private static final Long NO_TENANT = 0L;

    /**
     * Gives the company for a new Hibernate session. Hibernate asks once, when the session opens.
     *
     * @return the id from {@link TenantContext}, or {@link #NO_TENANT} if none is set
     */
    @Override
    public Long resolveCurrentTenantIdentifier() {
        Long tenantId = TenantContext.get();
        return tenantId != null ? tenantId : NO_TENANT;
    }

    /**
     * Tells Hibernate when to leave out the company filter.
     *
     * @param tenantId the current company
     * @return {@code true} for an admin
     */
    @Override
    public boolean isRoot(Long tenantId) {
        return TenantContext.ALL_COMPANIES.equals(tenantId);
    }

    /**
     * Makes Hibernate refuse to reuse an open session for a different company.
     *
     * @return always {@code true}
     */
    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }

    /**
     * Registers this class with Hibernate.
     *
     * @param hibernateProperties the settings Hibernate starts with
     */
    @Override
    public void customize(Map<String, Object> hibernateProperties) {
        hibernateProperties.put(MultiTenancySettings.MULTI_TENANT_IDENTIFIER_RESOLVER, this);
    }
}
