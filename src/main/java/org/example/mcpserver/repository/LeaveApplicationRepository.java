package org.example.mcpserver.repository;

import org.example.mcpserver.entity.LeaveApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LeaveApplicationRepository extends JpaRepository<LeaveApplication, UUID> {

    List<LeaveApplication> findByEmployeeIdOrderByStartDateDesc(String employeeId);
}