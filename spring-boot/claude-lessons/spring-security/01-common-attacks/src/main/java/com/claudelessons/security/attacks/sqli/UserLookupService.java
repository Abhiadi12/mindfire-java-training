package com.claudelessons.security.attacks.sqli;

import java.util.List;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;

/**
 * SQL Injection demo (the video's UserDetailsService, renamed for the same reason as AppUser).
 */
@Service
public class UserLookupService {

    private final EntityManager entityManager;

    public UserLookupService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * VULNERABLE: user input is glued into the SQL string.
     *
     * name = AA                ->  ... WHERE user_name = 'AA'                 -> 1 row
     * name = ' OR '1'='1       ->  ... WHERE user_name = '' OR '1'='1'        -> EVERY row
     *
     * The quote in the input closes the string literal, and the rest becomes SQL LOGIC.
     */
    @SuppressWarnings("unchecked")
    public List<AppUser> findByNameUnsafe(String name) {
        String sql = "SELECT * FROM user_details WHERE user_name = '" + name + "'";
        return entityManager.createNativeQuery(sql, AppUser.class).getResultList();
    }

    /**
     * SAFE: parameterized query. The SQL shape is sent to the DB first; the value is bound later
     * as pure DATA. ' OR '1'='1 is then just a weird name that matches nobody -> [].
     */
    @SuppressWarnings("unchecked")
    public List<AppUser> findByNameSafe(String name) {
        String sql = "SELECT * FROM user_details WHERE user_name = :name";
        return entityManager.createNativeQuery(sql, AppUser.class)
                .setParameter("name", name)
                .getResultList();
    }
}
