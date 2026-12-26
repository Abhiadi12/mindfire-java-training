package com.mindfire.leave.employee.service;

import com.mindfire.leave.employee.dto.request.CreateAdminRequest;
import com.mindfire.leave.employee.dto.response.AdminResponse;

/** Creates admins. */
public interface AdminService {

    /**
     * Creates another admin with the default admin password.
     *
     * @param request the validated request
     * @return the created admin
     */
    AdminResponse createAdmin(CreateAdminRequest request);
}
