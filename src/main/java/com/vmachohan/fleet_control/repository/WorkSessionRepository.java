package com.vmachohan.fleet_control.repository;

import com.vmachohan.fleet_control.model.Employee;
import com.vmachohan.fleet_control.model.WorkSession;
import com.vmachohan.fleet_control.model.WorkZone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkSessionRepository extends JpaRepository<WorkSession, Long> {

    // Find open session for a specific employee in a specific zone
    Optional<WorkSession> findByEmployeeAndWorkZoneAndStatus(
            Employee employee, WorkZone zone, WorkSession.SessionStatus status);

    // All sessions for an employee
    List<WorkSession> findByEmployeeOrderByCheckInDesc(Employee employee);

    // Sessions for an employee within a date range
    @Query("SELECT ws FROM WorkSession ws WHERE ws.employee = :employee " +
            "AND ws.checkIn >= :from AND ws.checkIn <= :to")
    List<WorkSession> findByEmployeeAndDateRange(
            @Param("employee") Employee employee,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);

    // Sum hours worked by employee in date range
    @Query("SELECT COALESCE(SUM(ws.hoursWorked), 0) FROM WorkSession ws " +
            "WHERE ws.employee = :employee AND ws.status = 'CLOSED' " +
            "AND ws.checkIn >= :from AND ws.checkIn <= :to")
    Double sumHoursByEmployeeAndDateRange(
            @Param("employee") Employee employee,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);
}
