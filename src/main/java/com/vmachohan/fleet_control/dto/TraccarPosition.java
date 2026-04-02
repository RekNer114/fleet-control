package com.vmachohan.fleet_control.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.Instant;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TraccarPosition {
    private Long id;
    private Long deviceId;
    private double latitude;
    private double longitude;
    private double altitude;
    private double speed;
    private Instant fixTime;
}
