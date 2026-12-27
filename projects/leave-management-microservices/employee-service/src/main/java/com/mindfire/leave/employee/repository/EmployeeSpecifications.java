package com.mindfire.leave.employee.repository;

import com.mindfire.leave.employee.dto.request.EmployeeFilter;
import com.mindfire.leave.employee.entity.Employee;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/** Builds the {@code WHERE} part of the employee list from the filters that were sent. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EmployeeSpecifications {

    /**
     * Adds one condition for every filter that is set. All of them must match.
     *
     * @param filter the filters, each may be {@code null}
     * @return the conditions
     */
    public static Specification<Employee> matches(EmployeeFilter filter) {
        return (employee, query, builder) -> {
            List<Predicate> conditions = new ArrayList<>();
            if (filter.departmentId() != null) {
                conditions.add(builder.equal(employee.get("department").get("id"), filter.departmentId()));
            }
            if (filter.role() != null) {
                conditions.add(builder.equal(employee.get("role"), filter.role()));
            }
            if (filter.status() != null) {
                conditions.add(builder.equal(employee.get("status"), filter.status()));
            }
            if (filter.name() != null) {
                var fullName = builder.concat(builder.concat(employee.get("firstName"), " "), employee.get("lastName"));
                conditions.add(builder.like(fullName, "%" + filter.name().strip() + "%"));
            }
            if (filter.managerId() != null) {
                conditions.add(builder.equal(employee.get("manager").get("id"), filter.managerId()));
            }
            return builder.and(conditions.toArray(new Predicate[0]));
        };
    }
}
