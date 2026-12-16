package com.mindfire.banking.enums;

/**
 * What a logged-in user is allowed to do.
 *
 * <p>
 * ADMIN is bank staff: creates customers and opens accounts. CUSTOMER can only use their own
 * account. The name is stored in {@code app_user.role} and later put in the JWT.
 */
public enum Role {

    ADMIN,
    CUSTOMER
}
