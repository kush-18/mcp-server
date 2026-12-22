package org.example.mcpserver.service;

import org.example.mcpserver.dto.LeaveApplicationResult;
import org.example.mcpserver.entity.LeaveApplication;
import org.example.mcpserver.repository.LeaveApplicationRepository;
import org.example.mcpserver.repository.LeaveBalanceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;

@Service
public class LeaveService {

    private final LeaveBalanceRepository balanceRepository;

    private final LeaveApplicationRepository applicationRepository;

    public LeaveService(
            LeaveBalanceRepository balanceRepository,
            LeaveApplicationRepository applicationRepository
    ) {
        this.balanceRepository = balanceRepository;
        this.applicationRepository = applicationRepository;
    }

    public int getRemainingCasualLeaves(String employeeId) {

        return balanceRepository
                .findByEmployeeIdAndLeaveType(
                        employeeId,
                        "CASUAL_LEAVE"
                )
                .map(balance -> balance.getBalanceDays())
                .orElse(0);
    }

    @Transactional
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

        String normalizedLeaveType =
                leaveType == null || leaveType.isBlank()
                        ? "CASUAL_LEAVE"
                        : leaveType.trim().toUpperCase(Locale.ROOT);

        if (normalizedLeaveType.equals("CASUAL")) {
            normalizedLeaveType = "CASUAL_LEAVE";
        }

        long numberOfDays =
                ChronoUnit.DAYS.between(startDate, endDate) + 1;

        int rowsUpdated = balanceRepository.deduct(
                employeeId,
                normalizedLeaveType,
                Math.toIntExact(numberOfDays)
        );

        if (rowsUpdated == 0) {
            throw new IllegalStateException(
                    "Insufficient " + normalizedLeaveType
                            + " leave balance for employee " + employeeId
            );
        }

        UUID applicationId = UUID.randomUUID();

        LeaveApplication application = new LeaveApplication(
                applicationId,
                employeeId,
                normalizedLeaveType,
                startDate,
                endDate,
                numberOfDays,
                reason,
                "PENDING_MANAGER_APPROVAL"
        );

        applicationRepository.save(application);

        return new LeaveApplicationResult(
                applicationId.toString(),
                employeeId,
                normalizedLeaveType,
                startDate,
                endDate,
                numberOfDays,
                reason,
                "PENDING_MANAGER_APPROVAL"
        );
    }
}