package com.vmachohan.fleet_control.repository;

import com.vmachohan.fleet_control.model.Employee;
import com.vmachohan.fleet_control.model.WorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, Long> {
    List<WorkSchedule> findByEmployee(Employee employee);
    Optional<WorkSchedule> findByEmployeeAndDayOfWeek(Employee employee, DayOfWeek day);
}
