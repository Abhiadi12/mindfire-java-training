package com.mindfire.leave.employee.repository;

import com.mindfire.leave.employee.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Reads companies. */
public interface TenantRepository extends JpaRepository<Tenant, Long> {

    /**
     * Finds a company by its code.
     *
     * @param code the code, in capital letters
     * @return the company, or empty
     */
    Optional<Tenant> findByCode(String code);
}
