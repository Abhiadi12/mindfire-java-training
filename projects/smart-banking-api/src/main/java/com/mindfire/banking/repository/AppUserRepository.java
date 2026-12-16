package com.mindfire.banking.repository;

import com.mindfire.banking.entity.AppUser;

import java.util.Optional;

/**
 * Reads and writes logins in the database.
 */
public interface AppUserRepository {

    /**
     * Inserts a new login.
     *
     * @param appUser the login to insert, without an id
     * @return the saved login, with its id and creation time
     */
    AppUser save(AppUser appUser);

    /**
     * Finds a login by username.
     *
     * @param username the username, in lowercase
     * @return the login, or empty if none has this username
     */
    Optional<AppUser> findByUsername(String username);

    /**
     * Checks whether a username is already used.
     *
     * @param username the username, in lowercase
     * @return {@code true} if a login has this username
     */
    boolean existsByUsername(String username);
}
