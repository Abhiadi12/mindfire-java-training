package com.mindfire.leave.leaves.dto.response;

import com.mindfire.leave.leaves.enums.LeaveType;

/**
 * The days of one leave type in the current year.
 *
 * @param type      the leave type
 * @param allocated the days for the whole year
 * @param used      the days already taken
 * @param remaining the days that are left
 */
public record LeaveBalanceResponse(LeaveType type, int allocated, int used, int remaining) {
}
