package com.mindfire.banking.entity;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * A person who banks with us.
 *
 * <p>
 * Relationship: Customer 1 — 1 Account. The link is stored on the Account side
 * ({@code Account.customerId}), so Customer knows nothing about accounts.
 *
 * <p>
 * Fully immutable: all fields are final and there are no setters.
 * Two customers are equal when their ids match.
 */
public final class Customer {

    private final String id;
    private final String fullName;
    private final String email;
    private final String phone;
    private final LocalDateTime createdAt;

    /**
     * Creates a customer. The email is stored in lower case.
     *
     * @param id        unique id, for example "CUS-1"
     * @param fullName  customer's full name
     * @param email     email address
     * @param phone     phone number
     * @param createdAt when the customer was registered
     * @throws IllegalArgumentException if a text value is null or blank
     * @throws NullPointerException     if createdAt is null
     */
    public Customer(String id, String fullName, String email, String phone, LocalDateTime createdAt) {
        this.id = requireText(id, "id");
        this.fullName = requireText(fullName, "full name");
        this.email = requireText(email, "email").toLowerCase();
        this.phone = requireText(phone, "phone");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    /**
     * @return the unique customer id
     */
    public String getId() {
        return id;
    }

    /**
     * @return the customer's full name
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * @return the lower-case email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * @return the phone number
     */
    public String getPhone() {
        return phone;
    }

    /**
     * @return when the customer was registered; LocalDateTime is immutable, so it
     *         is safe to return
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Two Customer objects represent the same customer when their ids are equal,
     * even if other details differ.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Customer other))
            return false;
        return id.equals(other.id);
    }

    /**
     * Based on the id only, the same field {@link #equals(Object)} uses.
     */
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /**
     * Leaves out the phone number on purpose: toString output ends up in logs,
     * and personal data should not.
     */
    @Override
    public String toString() {
        return "Customer{id=" + id + ", name=" + fullName + ", email=" + email + "}";
    }

    /**
     * Guards the entity against a broken state. Format rules (valid email, phone)
     * belong to the validation layer, not here.
     *
     * @param value the text to check
     * @param field field name used in the error message
     * @return the value without leading or trailing spaces
     * @throws IllegalArgumentException if the value is null or blank
     */
    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Customer " + field + " must not be blank");
        }
        return value.strip();
    }
}
