package com.vmachohan.fleet_control.service;

import com.vmachohan.fleet_control.dto.TraccarDevice;
import com.vmachohan.fleet_control.model.Employee;
import com.vmachohan.fleet_control.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final TraccarDeviceService traccarDeviceService;

        public List<Employee> getAllEmployees() {
            return employeeRepository.findAll();
        }

        public Employee getEmployee(Long id) {
            return employeeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Employee not found: " + id));
        }

        @Transactional
        public Employee createEmployee(Employee employee) {
            // Also create a device in Traccar if uniqueId is provided
            if (employee.getTraccarDeviceUniqueId() != null) {
                try {
                    TraccarDevice device = traccarDeviceService.createDevice(
                            employee.getName(),
                            employee.getTraccarDeviceUniqueId()
                    );
                    if (device != null) {
                        employee.setTraccarDeviceId(device.getId());
                    }
                } catch (Exception e) {
                    log.warn("Could not create Traccar device (is Traccar running?): {}", e.getMessage());
                }
            }
            return employeeRepository.save(employee);
        }

    @Transactional
    public Employee createEmployee(Employee employee, TraccarDevice device) {
        // Also create a device in Traccar if uniqueId is provided
        if (employee.getTraccarDeviceId() != null && device != null) {
                    employee.setTraccarDeviceId(device.getId());
        }

        return employeeRepository.save(employee);
    }

        @Transactional
        public Employee updateEmployee(Long id, Employee updated) {
            Employee existing = getEmployee(id);
            existing.setName(updated.getName());
            existing.setEmail(updated.getEmail());
            existing.setPhone(updated.getPhone());
            existing.setStatus(updated.getStatus());
            return employeeRepository.save(existing);
        }

        @Transactional
        public void deleteEmployee(Long id) {
            Employee employee = getEmployee(id);
            if (employee.getTraccarDeviceId() != null) {
                try {
                    traccarDeviceService.deleteDevice(employee.getTraccarDeviceId());
                } catch (Exception e) {
                    log.warn("Could not delete Traccar device: {}", e.getMessage());
                }
            }
            employeeRepository.delete(employee);
        }
}
