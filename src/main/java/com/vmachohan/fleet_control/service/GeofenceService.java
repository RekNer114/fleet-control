package com.vmachohan.fleet_control.service;

import com.vmachohan.fleet_control.dto.TraccarPosition;
import com.vmachohan.fleet_control.model.Employee;
import com.vmachohan.fleet_control.model.WorkSession;
import com.vmachohan.fleet_control.model.WorkZone;
import com.vmachohan.fleet_control.repository.EmployeeRepository;
import com.vmachohan.fleet_control.repository.WorkScheduleRepository;
import com.vmachohan.fleet_control.repository.WorkSessionRepository;
import com.vmachohan.fleet_control.repository.WorkZoneRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeofenceService {

    private final EmployeeRepository employeeRepository;
    private final WorkZoneRepository workZoneRepository;
    private final WorkSessionRepository workSessionRepository;
    private final WorkScheduleRepository workScheduleRepository;

    @Transactional
    public void processPosition(Long traccarDeviceId, TraccarPosition position){
        Optional<Employee> employeeOpt = employeeRepository.findByTraccarDeviceId(traccarDeviceId);

        if(employeeOpt.isEmpty()){
            log.debug("No employee found for Traccar device {}", traccarDeviceId);
            return;
        }

        Employee employee = employeeOpt.get();
        List<WorkZone> activeWorkZones = workZoneRepository.findByActiveTrue();

        for(var zone : activeWorkZones){
            boolean insideZone = isInsideZone(position.getLatitude(), position.getLongitude(), zone);

            Optional<WorkSession> openSession = workSessionRepository
                    .findByEmployeeAndWorkZoneAndStatus(
                            employee, zone, WorkSession.SessionStatus.OPEN);

            if (insideZone && openSession.isEmpty()) {
                openSession(employee, zone);
            } else if (!insideZone && openSession.isPresent()) {
                // Left zone → close the session
                closeSession(openSession.get());
            }
        }


    }

    private void openSession(Employee employee, WorkZone zone){
        LocalDateTime now = LocalDateTime.now();
        boolean withinSchedule = isWithinSchedule(employee, zone, now);
        WorkSession session = WorkSession.builder()
                .employee(employee)
                .workZone(zone)
                .checkIn(now)
                .status(WorkSession.SessionStatus.OPEN)
                .withinSchedule(withinSchedule)
                .build();
        workSessionRepository.save(session);

        log.info("Session opened: employee={}, zone={}, withinSchedule={}",
                employee.getName(), zone.getName(), withinSchedule);

    }

    private void closeSession(WorkSession workSession) {
        workSession.closeSession();
        workSessionRepository.save(workSession);
        log.info("Session closed: employee={}, zone={}, hours={}",
                workSession.getEmployee().getName(),
                workSession.getWorkZone().getName(),
                workSession.getHoursWorked());
    }

    private boolean isWithinSchedule(Employee employee, WorkZone zone, LocalDateTime now) {
        DayOfWeek day = now.getDayOfWeek();
        LocalTime time = now.toLocalTime();

        return workScheduleRepository.findByEmployeeAndDayOfWeek(employee, day)
                .map(schedule -> schedule.getWorkZone().getId().equals(zone.getId()) &&
                        !time.isBefore(schedule.getShiftStart()) &&
                        !time.isAfter(schedule.getShiftEnd()))
                .orElse(false);
    }

    private boolean isInsideZone(double latitude, double longitude, WorkZone zone) {
        final int EARTH_RADIUS = 6371000;

        double dLat = Math.toRadians(latitude - zone.getLatitude());
        double dLon = Math.toRadians(longitude - zone.getLatitude());


        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(zone.getLatitude()))
                * Math.cos(Math.toRadians(latitude))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double distance = EARTH_RADIUS * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return distance <= zone.getRadiusMeters();


    }
}
