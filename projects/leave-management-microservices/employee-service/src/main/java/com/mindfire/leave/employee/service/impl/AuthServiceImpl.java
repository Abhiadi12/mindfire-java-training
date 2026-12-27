package com.mindfire.leave.employee.service.impl;

import com.mindfire.leave.common.tenant.TenantContext;
import com.mindfire.leave.employee.dto.request.LoginRequest;
import com.mindfire.leave.employee.dto.response.LoginResponse;
import com.mindfire.leave.employee.entity.Admin;
import com.mindfire.leave.employee.entity.Employee;
import com.mindfire.leave.employee.entity.Tenant;
import com.mindfire.leave.employee.enums.EmployeeStatus;
import com.mindfire.leave.employee.exception.InvalidCredentialsException;
import com.mindfire.leave.employee.repository.AdminRepository;
import com.mindfire.leave.employee.repository.EmployeeRepository;
import com.mindfire.leave.employee.repository.TenantRepository;
import com.mindfire.leave.employee.service.AuthService;
import com.mindfire.leave.employee.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/** Default {@link AuthService}. Logs only ids. */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final TenantRepository tenantRepository;
    private final EmployeeRepository employeeRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    /**
     * Without a company code the caller must be an admin, with one an employee.
     *
     * @param request the login details
     * @return who logged in
     */
    @Override
    public LoginResponse login(LoginRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (request.companyCode() == null || request.companyCode().isBlank()) {
            return loginAdmin(email, request.password());
        }
        return loginEmployee(request.companyCode(), email, request.password());
    }

    /**
     * Logs in an admin.
     *
     * @param email    the email, in lowercase
     * @param password the typed password
     * @return the admin's id and role
     */
    private LoginResponse loginAdmin(String email, String password) {
        Admin admin = adminRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);
        checkPassword(password, admin.getPasswordHash());
        log.info("Admin {} logged in", admin.getId());
        return new LoginResponse(tokenService.createToken(admin.getId(), "ADMIN", null), "ADMIN");
    }

    /**
     * Logs in an employee. Finds the company first, because emails are unique only inside one.
     *
     * @param companyCode the company code
     * @param email       the email, in lowercase
     * @param password    the typed password
     * @return the employee's id and role
     */
    private LoginResponse loginEmployee(String companyCode, String email, String password) {
        Tenant tenant = tenantRepository.findByCode(companyCode.toUpperCase(Locale.ROOT))
                .orElseThrow(InvalidCredentialsException::new);
        TenantContext.set(tenant.getId());
        try {
            Employee employee = employeeRepository.findByEmail(email)
                    .orElseThrow(InvalidCredentialsException::new);
            checkPassword(password, employee.getPasswordHash());
            if (employee.getStatus() != EmployeeStatus.ACTIVE) {
                throw new InvalidCredentialsException();
            }
            log.info("Employee {} logged in", employee.getId());
            String role = employee.getRole().name();
            return new LoginResponse(tokenService.createToken(employee.getId(), role, tenant.getId()), role);
        } finally {
            TenantContext.clear();
        }
    }

    /**
     * Stops the login if the password is wrong.
     *
     * @param password     the typed password
     * @param passwordHash the saved hash
     */
    private void checkPassword(String password, String passwordHash) {
        if (!passwordEncoder.matches(password, passwordHash)) {
            throw new InvalidCredentialsException();
        }
    }
}
