package org.example.mcpserver.service;

import org.example.mcpserver.dto.LeaveApplicationResult;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

@Service
public class LeaveService {

    public final Map<String, Integer> casualLeaveBalances =
            Map.of(
                    "EMP101", 8,
                    "EMP102", 4,
                    "EMP103", 0
            );

    public int getRemainingCasualLeaves(String employeeId) {

        return casualLeaveBalances.getOrDefault(employeeId, 0);
    }

    public LeaveApplicationResult applyLeave(
            String employeeId,
            String leaveType,
            LocalDate startDate,
            LocalDate endDate,
            String reason
    ) {

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date."
            );
        }

        long numberOfDays =
                ChronoUnit.DAYS.between(startDate, endDate) + 1;

        return new LeaveApplicationResult(
                UUID.randomUUID().toString(),
                employeeId,
                leaveType,
                startDate,
                endDate,
                numberOfDays,
                reason,
                "PENDING_MANAGER_APPROVAL"
        );
    }


}