package org.example.mcpserver.entity;


import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "leave_applications")
public class LeaveApplication {

    @Id
    @Column(name = "application_id")
    private UUID applicationId;

    @Column(name = "employee_id", nullable = false)
    private String employeeId;

    @Column(name = "leave_type", nullable = false)
    private String leaveType;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "number_of_days", nullable = false)
    private Long numberOfDays;

    @Column(length = 500)
    private String reason;

    @Column(nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public LeaveApplication() {
    }

    public LeaveApplication(
            UUID applicationId,
            String employeeId,
            String leaveType,
            LocalDate startDate,
            LocalDate endDate,
            Long numberOfDays,
            String reason,
            String status
    ) {
        this.applicationId = applicationId;
        this.employeeId = employeeId;
        this.leaveType = leaveType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.numberOfDays = numberOfDays;
        this.reason = reason;
        this.status = status;
        this.createdAt = Instant.now();
    }
}
