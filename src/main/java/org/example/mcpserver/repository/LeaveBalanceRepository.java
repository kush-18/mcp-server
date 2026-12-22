package org.example.mcpserver.repository;

import org.example.mcpserver.entity.LeaveBalance;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LeaveBalanceRepository
        extends JpaRepository<LeaveBalance, Long> {

    Optional<LeaveBalance> findByEmployeeIdAndLeaveType(
            String employeeId,
            String leaveType
    );

    @Modifying
    @Query("""
                UPDATE LeaveBalance lb
                SET lb.balanceDays = lb.balanceDays - :days
                WHERE lb.employeeId = :employeeId
                AND lb.leaveType = :leaveType
                AND lb.balanceDays >= :days
            """)
    int deduct(
            @Param("employeeId") String employeeId,
            @Param("leaveType") String leaveType,
            @Param("days") int days
    );
}