package com.mindfire.leave.employee.entity;

import com.mindfire.leave.employee.enums.EmployeeStatus;
import com.mindfire.leave.employee.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * A person who works for one company. The employee code and the joining date can't change later,
 * so they have no setter.
 */
@Entity
@Table(name = "employee")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Employee extends BaseEntity {

    @Column(name = "employee_code", nullable = false, updatable = false, length = 10)
    private String employeeCode;

    @Setter
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Setter
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    /** Always lowercase. */
    @Setter
    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Setter
    @Column(name = "phone", nullable = false, length = 10)
    private String phone;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EmployeeStatus status;

    @Column(name = "joined_on", nullable = false, updatable = false)
    private LocalDate joinedOn;

    /** Many employees belong to one department. Loaded only when it is used. */
    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    /** Many employees report to one manager, who is an employee too. {@code null} at the top. */
    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;

    /** Goes up by one on every update, so two people can't overwrite each other's change. */
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    /**
     * Gives the first and last name together.
     *
     * @return the full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
