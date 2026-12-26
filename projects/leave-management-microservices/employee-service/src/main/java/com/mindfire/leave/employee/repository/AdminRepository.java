package com.mindfire.leave.employee.repository;

import com.mindfire.leave.employee.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

/** Reads and saves admins. */
public interface AdminRepository extends JpaRepository<Admin, Long> {
}
