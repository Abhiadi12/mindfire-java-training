package com.mindfire.leave.employee.enums;

/** What an employee may do in the system. */
public enum Role {

    /** Works with their own data and leave only. */
    EMPLOYEE,

    /** Also sees and decides for the people who report to them. */
    MANAGER,

    /** Manages all employees and departments of the company. */
    ADMIN
}
