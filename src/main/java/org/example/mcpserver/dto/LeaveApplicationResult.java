package org.example.mcpserver.dto;

import java.time.LocalDate;

public record LeaveApplicationResult(
        String requestId,
        String employeeId,
        String leaveType,
        LocalDate startDate,
        LocalDate endDate,
        long numberOfDays,
        String reason,
        String status
) {
}