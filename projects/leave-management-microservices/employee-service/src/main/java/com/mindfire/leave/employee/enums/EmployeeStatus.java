package com.mindfire.leave.employee.enums;

/** Whether a person still works here. */
public enum EmployeeStatus {

    /** Works here. */
    ACTIVE,

    /** Has left. The row stays, because the leave history still points to it. */
    INACTIVE
}
