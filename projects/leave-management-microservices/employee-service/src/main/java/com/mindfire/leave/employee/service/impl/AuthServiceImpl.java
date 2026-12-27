package com.mindfire.leave.employee.service.impl;

import com.mindfire.leave.common.exception.TooManyRequestsException;
import com.mindfire.leave.common.tenant.TenantContext;
import com.mindfire.leave.employee.dto.request.LoginRequest;
import com.mindfire.leave.employee.dto.request.RefreshTokenRequest;
import com.mindfire.leave.employee.dto.response.LoginResponse;
import com.mindfire.leave.employee.entity.Admin;
import com.mindfire.leave.employee.entity.Employee;
import com.mindfire.leave.employee.entity.RefreshToken;
import com.mindfire.leave.employee.entity.Tenant;
import com.mindfire.leave.employee.enums.EmployeeStatus;
import com.mindfire.leave.employee.exception.InvalidCredentialsException;
import com.mindfire.leave.employee.exception.InvalidRefreshTokenException;
import com.mindfire.leave.employee.repository.AdminRepository;
import com.mindfire.leave.employee.repository.EmployeeRepository;
import com.mindfire.leave.employee.repository.TenantRepository;
import com.mindfire.leave.employee.service.AuthService;
import com.mindfire.leave.employee.service.RefreshTokenService;
import com.mindfire.leave.employee.service.TokenService;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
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

    private static final String ADMIN = "ADMIN";

    private final TenantRepository tenantRepository;
    private final EmployeeRepository employeeRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final RefreshTokenService refreshTokenService;

    /**
     * Without a company code the caller must be an admin, with one an employee. Too many logins in
     * a short time go to {@link #tooManyLogins} instead.
     *
     * @param request the login details
     * @return the tokens and the role
     */
    @Override
    @RateLimiter(name = "login", fallbackMethod = "tooManyLogins")
    public LoginResponse login(LoginRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (request.companyCode() == null || request.companyCode().isBlank()) {
            return loginAdmin(email, request.password());
        }
        return loginEmployee(request.companyCode(), email, request.password());
    }

    /**
     * Runs instead of {@link #login} when the limit is reached. The password is not even checked.
     *
     * @param request the login details, not used
     * @param ex      thrown by the rate limiter
     * @return never, it always throws
     */
    private LoginResponse tooManyLogins(LoginRequest request, RequestNotPermitted ex) {
        throw new TooManyRequestsException("Too many logins. Please try again in a few seconds");
    }

    /**
     * Uses up the old refresh token and gives new tokens. Reads the role again, because it may have
     * changed since the last time.
     *
     * @param request the refresh token
     * @return the new tokens and the role
     */
    @Override
    public LoginResponse refresh(RefreshTokenRequest request) {
        RefreshToken old = refreshTokenService.use(request.refreshToken());
        String role = findRole(old.getUserId(), old.getTenantId());
        log.info("{} {} refreshed the login", role, old.getUserId());
        return new LoginResponse(tokenService.createToken(old.getUserId(), role, old.getTenantId()),
                refreshTokenService.createNext(old), role);
    }

    /**
     * Cancels the refresh token. The access token still works until it expires.
     *
     * @param request the refresh token
     */
    @Override
    public void logout(RefreshTokenRequest request) {
        refreshTokenService.cancel(request.refreshToken());
    }

    /**
     * Finds the current role. Stops if the person has left.
     *
     * @param userId   the employee id or admin id
     * @param tenantId the company, or {@code null} for an admin
     * @return EMPLOYEE, MANAGER or ADMIN
     */
    private String findRole(Long userId, Long tenantId) {
        if (tenantId == null) {
            return ADMIN;
        }
        TenantContext.set(tenantId);
        try {
            return employeeRepository.findById(userId)
                    .filter(employee -> employee.getStatus() == EmployeeStatus.ACTIVE)
                    .map(employee -> employee.getRole().name())
                    .orElseThrow(InvalidRefreshTokenException::new);
        } finally {
            TenantContext.clear();
        }
    }

    /**
     * Logs in an admin.
     *
     * @param email    the email, in lowercase
     * @param password the typed password
     * @return the tokens and the role
     */
    private LoginResponse loginAdmin(String email, String password) {
        Admin admin = adminRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);
        checkPassword(password, admin.getPasswordHash());
        log.info("Admin {} logged in", admin.getId());
        return new LoginResponse(tokenService.createToken(admin.getId(), ADMIN, null),
                refreshTokenService.create(admin.getId(), null), ADMIN);
    }

    /**
     * Logs in an employee. Finds the company first, because emails are unique only inside one.
     *
     * @param companyCode the company code
     * @param email       the email, in lowercase
     * @param password    the typed password
     * @return the tokens and the role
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
            return new LoginResponse(tokenService.createToken(employee.getId(), role, tenant.getId()),
                    refreshTokenService.create(employee.getId(), tenant.getId()), role);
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
