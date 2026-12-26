package com.mindfire.leave.employee.enums;

/** What an employee may do in the system. Admins are not employees, so they are not here. */
public enum Role {

    /** Works with their own data and leave only. */
    EMPLOYEE,

    /** Also sees and decides for the people who report to them. */
    MANAGER
}
