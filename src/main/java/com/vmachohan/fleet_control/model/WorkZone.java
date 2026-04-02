package com.vmachohan.fleet_control.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="work_zones")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkZone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    private String description;

    // Center of the geofence
    private double latitude;
    private double longitude;

    // Radius in meters
    @Positive
    @Builder.Default
    private double radiusMeters = 1000.0;

    @Builder.Default
    private boolean active = true;
}
