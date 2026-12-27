package com.mindfire.leave.employee.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * A company. It has no {@code @TenantId}, because login must find it before the company is known.
 * We only read it.
 */
@Entity
@Table(name = "tenant")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Tenant {

    @Id
    private Long id;

    /** What people type at login, for example {@code MINDFIRE}. */
    @Column(name = "code", nullable = false, length = 30)
    private String code;
}
