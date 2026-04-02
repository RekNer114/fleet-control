    package com.vmachohan.fleet_control.controller;

    import com.vmachohan.fleet_control.dto.TraccarDevice;
    import com.vmachohan.fleet_control.model.Employee;
    import com.vmachohan.fleet_control.service.EmployeeService;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;

    @RestController
    @RequestMapping("/employee")
    public class EmployeeController {
        private final EmployeeService employeeService;

        private EmployeeController(EmployeeService employeeService){
            this.employeeService = employeeService;
        }

        @GetMapping("/{id}")
        public ResponseEntity<Employee> getEmployee(@PathVariable Long id){
            Employee employee = employeeService.getEmployee(id);

            return ResponseEntity.ok(employee);
        }

        @PostMapping
        public ResponseEntity<Employee> addEmployee(@RequestBody Employee newEmployee){
            Employee savedEmployee = employeeService.createEmployee(newEmployee);

            return ResponseEntity.status(201).body(savedEmployee);
        }

    }
