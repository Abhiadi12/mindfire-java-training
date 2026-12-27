package com.mindfire.leave.leaves.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The kinds of leave, each with its days per year. */
@Getter
@RequiredArgsConstructor
public enum LeaveType {

    /** A short leave for personal reasons. */
    CASUAL(12),

    /** When you are ill. */
    SICK(10);

    private final int daysPerYear;
}
