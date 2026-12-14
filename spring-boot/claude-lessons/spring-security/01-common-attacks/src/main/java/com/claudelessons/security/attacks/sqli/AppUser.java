package com.claudelessons.security.attacks.sqli;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Maps the user_details table.
 *
 * The video names this class "UserDetails". In a Spring Security project avoid that name:
 * org.springframework.security.core.userdetails.UserDetails is a core Security interface
 * you'll implement in the coming lessons, and the clash makes imports confusing.
 */
@Entity
@Table(name = "user_details")
public class AppUser {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "user_name")
    private String name;

    private String phone;

    protected AppUser() {
        // JPA needs a no-args constructor
    }

    public Long getUserId() { return userId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
}
