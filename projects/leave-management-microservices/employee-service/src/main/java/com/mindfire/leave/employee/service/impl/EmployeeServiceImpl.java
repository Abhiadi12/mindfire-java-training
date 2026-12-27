package com.mindfire.leave.employee.service.impl;

import com.mindfire.leave.common.dto.response.PageResponse;
import com.mindfire.leave.common.exception.BadInputException;
import com.mindfire.leave.common.exception.BusinessRuleException;
import com.mindfire.leave.common.exception.DuplicateResourceException;
import com.mindfire.leave.common.exception.ResourceNotFoundException;
import com.mindfire.leave.employee.dto.request.CreateEmployeeRequest;
import com.mindfire.leave.employee.dto.request.EmployeeFilter;
import com.mindfire.leave.employee.dto.request.UpdateEmployeeRequest;
import com.mindfire.leave.employee.dto.response.EmployeeResponse;
import com.mindfire.leave.employee.entity.Department;
import com.mindfire.leave.employee.entity.Employee;
import com.mindfire.leave.employee.enums.EmployeeStatus;
import com.mindfire.leave.employee.enums.Role;
import com.mindfire.leave.employee.mapper.EmployeeMapper;
import com.mindfire.leave.employee.repository.DepartmentRepository;
import com.mindfire.leave.employee.repository.EmployeeRepository;
import com.mindfire.leave.employee.repository.EmployeeSpecifications;
import com.mindfire.leave.employee.service.EmailService;
import com.mindfire.leave.employee.service.EmployeeService;
import com.mindfire.leave.employee.util.PasswordGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/** Default {@link EmployeeService}. Logs only ids, never names, emails or phone numbers. */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private static final String EMPLOYEE = "Employee";

    /** The fields a client may sort by. */
    private static final List<String> SORT_FIELDS =
            List.of("employeeCode", "firstName", "lastName", "joinedOn", "role", "status");

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    /**
     * Takes the company from the department, refuses a code it already uses, then saves the employee and emails them a random
     * first password. Only the hash of it is stored. The database refuses a used email or phone.
     *
     * @param request the validated request
     * @return the created employee
     */
    @Override
    @Transactional
    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        Department department = findDepartment(request.departmentId());
        Long tenantId = department.getTenantId();
        Employee manager = findManager(request.managerId(), tenantId);

        String password = PasswordGenerator.generate();
        Employee employee = employeeMapper.toEntity(request, passwordEncoder.encode(password), department, manager);
        employee.setTenantId(tenantId);

        if (employeeRepository.existsByTenantIdAndEmployeeCode(tenantId, employee.getEmployeeCode())) {
            throw new DuplicateResourceException(EMPLOYEE, "employee code");
        }

        employeeRepository.save(employee);
        log.info("Employee {} created", employee.getId());
        emailService.sendPassword(employee.getId(), employee.getEmail(), employee.getFirstName(), password);
        return employeeMapper.toResponse(employee);
    }

    /**
     * Returns one employee.
     *
     * @param id the employee id
     * @return the employee
     */
    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployee(Long id) {
        return employeeMapper.toResponse(findEmployee(id));
    }

    /**
     * Returns one page of employees.
     *
     * @param filter   the conditions
     * @param pageable the page number, size and order
     * @return the page, which may be empty
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> getEmployees(EmployeeFilter filter, Pageable pageable) {
        Page<Employee> page = employeeRepository.findAll(
                EmployeeSpecifications.matches(filter), withSafeSort(pageable));
        List<EmployeeResponse> employees = page.getContent().stream()
                .map(employeeMapper::toResponse)
                .toList();
        return PageResponse.of(employees, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    /**
     * Changes an employee. No {@code save()} call is needed, because the employee is managed.
     *
     * @param id      the employee id
     * @param request the validated request
     * @return the changed employee
     */
    @Override
    @Transactional
    public EmployeeResponse updateEmployee(Long id, UpdateEmployeeRequest request) {
        Employee employee = findEmployee(id);
        Department department = findDepartment(request.departmentId());
        if (!department.getTenantId().equals(employee.getTenantId())) {
            throw new BusinessRuleException("The department must belong to the same company");
        }
        Employee manager = findManager(request.managerId(), employee.getTenantId());
        checkNoCircle(employee, manager);

        if (request.role() == Role.EMPLOYEE) {
            checkHasNoTeam(id);
        }

        employee.setFirstName(request.firstName().strip());
        employee.setLastName(request.lastName().strip());
        employee.setEmail(request.email().toLowerCase(Locale.ROOT));
        employee.setPhone(request.phone());
        employee.setRole(request.role());
        employee.setDepartment(department);
        employee.setManager(manager);
        log.info("Employee {} updated", id);
        return employeeMapper.toResponse(employee);
    }

    /**
     * Sets the status to INACTIVE. Refused while active people still report to this person.
     *
     * @param id the employee id
     */
    @Override
    @Transactional
    public void deactivateEmployee(Long id) {
        Employee employee = findEmployee(id);
        checkHasNoTeam(id);
        employee.setStatus(EmployeeStatus.INACTIVE);
        log.info("Employee {} deactivated", id);
    }

    /**
     * Loads an employee of the current company.
     *
     * @param id the employee id
     * @return the entity
     */
    private Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(EMPLOYEE, "id", id));
    }

    /**
     * Loads a department of the current company.
     *
     * @param id the department id
     * @return the entity
     */
    private Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
    }

    /**
     * Loads a manager and checks that this person can have a team.
     *
     * @param id       the manager's id, or {@code null} for none
     * @param tenantId the company of the employee
     * @return the manager, or {@code null}
     */
    private Employee findManager(Long id, Long tenantId) {
        if (id == null) {
            return null;
        }
        Employee manager = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Manager", "id", id));
        if (!manager.getTenantId().equals(tenantId)) {
            throw new BusinessRuleException("The manager must belong to the same company");
        }
        if (manager.getStatus() != EmployeeStatus.ACTIVE || manager.getRole() == Role.EMPLOYEE) {
            throw new BusinessRuleException("The manager must be active and have the role MANAGER");
        }
        return manager;
    }

    /**
     * Walks up from the new manager to the top. If the employee is on that path, the two would
     * manage each other.
     *
     * @param employee the employee who gets the manager
     * @param manager  the new manager, or {@code null}
     */
    private void checkNoCircle(Employee employee, Employee manager) {
        for (Employee boss = manager; boss != null; boss = boss.getManager()) {
            if (boss.getId().equals(employee.getId())) {
                throw new BusinessRuleException("An employee can't report to themselves or to someone below them");
            }
        }
    }

    /**
     * Refuses if active people report to this person.
     *
     * @param id the employee id
     */
    private void checkHasNoTeam(Long id) {
        if (employeeRepository.existsByManagerIdAndStatus(id, EmployeeStatus.ACTIVE)) {
            throw new BusinessRuleException("This person still has a team. Give the team another manager first");
        }
    }

    /**
     * Refuses unknown sort fields. Also sorts by id at the end: people with the same last name
     * then always come in the same order, so nobody is shown on two pages.
     *
     * @param pageable what the client asked for
     * @return the same page with a safe order
     */
    private Pageable withSafeSort(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!SORT_FIELDS.contains(order.getProperty())) {
                throw new BadInputException("Can't sort by this field. Use one of: " + String.join(", ", SORT_FIELDS));
            }
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                pageable.getSort().and(Sort.by("id")));
    }
}
