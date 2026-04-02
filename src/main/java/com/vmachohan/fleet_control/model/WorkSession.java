package com.vmachohan.fleet_control.model;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "work_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_zone_id", nullable = false)
    private WorkZone workZone;

    private LocalDateTime checkIn;
    private LocalDateTime checkOut;

    // Calculated when session closes
    private Double hoursWorked;

    // Was this within the employee's scheduled shift?
    private Boolean withinSchedule;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private SessionStatus status = SessionStatus.OPEN;

    public enum SessionStatus {
        OPEN, CLOSED
    }

    public void closeSession() {
        this.checkOut = LocalDateTime.now();
        this.status = SessionStatus.CLOSED;
        if (this.checkIn != null) {
            long minutes = ChronoUnit.MINUTES.between(this.checkIn, this.checkOut);
            this.hoursWorked = Math.round((minutes / 60.0) * 100.0) / 100.0;
        }
    }
}