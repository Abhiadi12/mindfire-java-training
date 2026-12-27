package com.mindfire.leave.employee.service.impl;

import com.mindfire.leave.common.exception.BusinessRuleException;
import com.mindfire.leave.common.exception.DuplicateResourceException;
import com.mindfire.leave.common.exception.ResourceNotFoundException;
import com.mindfire.leave.employee.dto.request.CreateDepartmentRequest;
import com.mindfire.leave.employee.dto.request.DepartmentRequest;
import com.mindfire.leave.employee.dto.response.DepartmentResponse;
import com.mindfire.leave.employee.entity.Department;
import com.mindfire.leave.employee.entity.Tenant;
import com.mindfire.leave.employee.mapper.DepartmentMapper;
import com.mindfire.leave.employee.repository.DepartmentRepository;
import com.mindfire.leave.employee.repository.EmployeeRepository;
import com.mindfire.leave.employee.repository.TenantRepository;
import com.mindfire.leave.employee.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/** Default {@link DepartmentService}. */
@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private static final String DEPARTMENT = "Department";

    private final TenantRepository tenantRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentMapper departmentMapper;

    /**
     * Finds the company, refuses a name it already uses, then saves the department.
     *
     * @param request the validated request
     * @return the created department
     */
    @Override
    @Transactional
    public DepartmentResponse createDepartment(CreateDepartmentRequest request) {
        String code = request.companyCode().strip().toUpperCase(Locale.ROOT);
        Tenant tenant = tenantRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "code", code));

        Department department = departmentMapper.toEntity(request);
        department.setTenantId(tenant.getId());
        if (departmentRepository.existsByTenantIdAndName(tenant.getId(), department.getName())) {
            throw new DuplicateResourceException(DEPARTMENT, "name");
        }
        departmentRepository.save(department);
        log.info("Department {} created", department.getId());
        return departmentMapper.toResponse(department);
    }

    /**
     * Returns one department.
     *
     * @param id the department id
     * @return the department
     */
    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartment(Long id) {
        return departmentMapper.toResponse(findDepartment(id));
    }

    /**
     * Returns all departments, sorted by name.
     *
     * @return the departments, or an empty list
     */
    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll(Sort.by("name")).stream()
                .map(departmentMapper::toResponse)
                .toList();
    }

    /**
     * Changes the name. There is no {@code save()} call: the department is managed, so Hibernate
     * writes the change when the transaction ends.
     *
     * @param id      the department id
     * @param request the validated request
     * @return the changed department
     */
    @Override
    @Transactional
    public DepartmentResponse renameDepartment(Long id, DepartmentRequest request) {
        Department department = findDepartment(id);
        String name = request.name().strip();
        if (departmentRepository.existsByTenantIdAndNameAndIdNot(department.getTenantId(), name, id)) {
            throw new DuplicateResourceException(DEPARTMENT, "name");
        }
        department.setName(name);
        log.info("Department {} renamed", id);
        return departmentMapper.toResponse(department);
    }

    /**
     * Deletes a department. Refused while it has employees, including those who have left.
     *
     * @param id the department id
     */
    @Override
    @Transactional
    public void deleteDepartment(Long id) {
        Department department = findDepartment(id);
        if (employeeRepository.existsByDepartmentId(id)) {
            throw new BusinessRuleException("This department still has employees");
        }
        departmentRepository.delete(department);
        log.info("Department {} deleted", id);
    }

    /**
     * Loads a department of the current company.
     *
     * @param id the department id
     * @return the entity
     * @throws ResourceNotFoundException if it doesn't exist or belongs to another company
     */
    private Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(DEPARTMENT, "id", id));
    }
}
