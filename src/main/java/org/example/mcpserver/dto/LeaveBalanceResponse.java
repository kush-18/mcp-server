package org.example.mcpserver.dto;

public record LeaveBalanceResponse(
        String employeeId,
        String leaveType,
        int remainingLeaves
) {
}