package com.vmachohan.fleet_control.repository;

import com.vmachohan.fleet_control.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByTraccarDeviceId(Long traccarDeviceId);
    Optional<Employee> findByTraccarDeviceUniqueId(String uniqueId);
}
