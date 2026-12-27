package com.mindfire.leave.employee.repository;

import com.mindfire.leave.employee.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Reads and saves admins. */
public interface AdminRepository extends JpaRepository<Admin, Long> {

    /**
     * Finds an admin by email.
     *
     * @param email the email, in lowercase
     * @return the admin, or empty
     */
    Optional<Admin> findByEmail(String email);
}
