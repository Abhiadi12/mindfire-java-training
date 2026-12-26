package com.mindfire.leave.employee.service.impl;

import com.mindfire.leave.employee.dto.request.CreateAdminRequest;
import com.mindfire.leave.employee.dto.response.AdminResponse;
import com.mindfire.leave.employee.entity.Admin;
import com.mindfire.leave.employee.repository.AdminRepository;
import com.mindfire.leave.employee.service.AdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/** Default {@link AdminService}. Logs only ids. */
@Slf4j
@Service
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final String defaultPassword;

    /**
     * Written by hand, because {@code @Value} has to be on the parameter.
     *
     * @param adminRepository saves the admin
     * @param passwordEncoder hashes the password
     * @param defaultPassword the first password of every admin, from the settings
     */
    public AdminServiceImpl(AdminRepository adminRepository, PasswordEncoder passwordEncoder,
                            @Value("${app.admin.default-password}") String defaultPassword) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.defaultPassword = defaultPassword;
    }

    /**
     * Saves the admin. The database refuses an email that another admin already uses.
     *
     * @param request the validated request
     * @return the created admin
     */
    @Override
    @Transactional
    public AdminResponse createAdmin(CreateAdminRequest request) {
        Admin admin = Admin.builder()
                .name(request.name().strip())
                .email(request.email().toLowerCase(Locale.ROOT))
                .passwordHash(passwordEncoder.encode(defaultPassword))
                .build();
        adminRepository.save(admin);
        log.info("Admin {} created", admin.getId());
        return new AdminResponse(admin.getId(), admin.getName(), admin.getEmail());
    }
}
