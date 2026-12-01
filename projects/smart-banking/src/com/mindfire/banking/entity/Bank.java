package com.mindfire.banking.entity;

/**
 * A bank that holds accounts.
 *
 * <p>
 * The app has one bank today, but every Account stores a bankId,
 * so supporting several banks later is a data change, not a redesign.
 *
 * <p>
 * Fully immutable: all fields are final, there are no setters, and the class is
 * final.
 * Two banks are equal when their ids match.
 */
public final class Bank {

    private final String id;
    private final String name;
    private final String code;

    /**
     * Creates a bank.
     *
     * @param id   unique id, for example "BNK-1"
     * @param name bank name, for example "Mindfire Bank"
     * @param code short code used in account numbers, stored in upper case, for
     *             example "MFB"
     * @throws IllegalArgumentException if any value is null or blank
     */
    public Bank(String id, String name, String code) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.code = requireText(code, "code").toUpperCase();
    }

    /**
     * @return the unique bank id
     */
    public String getId() {
        return id;
    }

    /**
     * @return the bank name
     */
    public String getName() {
        return name;
    }

    /**
     * @return the upper-case bank code
     */
    public String getCode() {
        return code;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Bank other))
            return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Bank{id=" + id + ", name=" + name + ", code=" + code + "}";
    }

    /**
     * Guards the entity against a broken state.
     * 
     * @param value the text to check
     * @param field field name used in the error message
     * @return the value without leading or trailing spaces
     * @throws IllegalArgumentException if the value is null or blank
     */
    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Bank " + field + " must not be blank");
        }
        return value.strip();
    }
}
