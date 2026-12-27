package com.mindfire.leave.employee.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/**
 * A refresh token of one login. The company has no {@code @TenantId}, because we must find the
 * row before we know the company.
 */
@Entity
@Table(name = "refresh_token")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The SHA-256 hash, never the token itself. */
    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;

    /** An employee id, or an admin id if there is no company. */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** The company, or {@code null} for an admin. */
    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    /** {@code true} after it was used once, or after logout. */
    @Column(name = "revoked", nullable = false)
    private boolean revoked;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
