package com.mindfire.leave.employee.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Regex rules shared by the request DTOs, used with {@code @Pattern}. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ValidationPatterns {

    /** Starts with a letter, then letters, spaces, dots or apostrophes. 2 to 50 characters. */
    public static final String NAME_REGEX = "^[A-Za-z][A-Za-z .']{1,49}$";

    /** A simple email check: text, {@code @}, domain, dot, and at least 2 letters. */
    public static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    /** An Indian mobile number: 10 digits, starting with 6, 7, 8 or 9. */
    public static final String PHONE_REGEX = "^[6-9]\\d{9}$";

    /** {@code EMP} and 4 digits, for example {@code EMP0001}. */
    public static final String EMPLOYEE_CODE_REGEX = "^EMP\\d{4}$";
}
