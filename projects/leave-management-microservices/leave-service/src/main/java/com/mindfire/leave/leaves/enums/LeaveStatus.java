package com.mindfire.leave.leaves.enums;

/** Where a leave request is right now. */
public enum LeaveStatus {

    /** Waiting for the manager. */
    PENDING,

    /** Accepted. The days are taken from the balance. */
    APPROVED,

    /** Refused. The balance does not change. */
    REJECTED
}
