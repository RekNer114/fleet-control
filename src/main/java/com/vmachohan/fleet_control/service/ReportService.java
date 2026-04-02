package com.vmachohan.fleet_control.service;


import com.vmachohan.fleet_control.model.Employee;
import com.vmachohan.fleet_control.model.WorkSession;
import com.vmachohan.fleet_control.repository.WorkSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final WorkSessionRepository workSessionRepository;
    private final EmployeeService employeeService;

    public List<WorkSession> getSessionsForEmployee(Long employeeId, LocalDateTime from, LocalDateTime to) {
        Employee employee = employeeService.getEmployee(employeeId);
        return workSessionRepository.findByEmployeeAndDateRange(employee, from, to);
    }

    public Double getTotalHoursForEmployee(Long employeeId, LocalDateTime from, LocalDateTime to) {
        Employee employee = employeeService.getEmployee(employeeId);
        return workSessionRepository.sumHoursByEmployeeAndDateRange(employee, from, to);
    }

    public Map<String, Object> getMonthlyReport(Long employeeId, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime from = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime to = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        Employee employee = employeeService.getEmployee(employeeId);
        List<WorkSession> sessions = workSessionRepository.findByEmployeeAndDateRange(employee, from, to);
        Double totalHours = workSessionRepository.sumHoursByEmployeeAndDateRange(employee, from, to);
        long scheduledSessions = sessions.stream().filter(s -> Boolean.TRUE.equals(s.getWithinSchedule())).count();

        return Map.of(
                "employee", employee.getName(),
                "period", yearMonth.toString(),
                "totalHours", totalHours != null ? totalHours : 0.0,
                "totalSessions", sessions.size(),
                "sessionsWithinSchedule", scheduledSessions,
                "sessions", sessions
        );
    }
}

