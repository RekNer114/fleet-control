package com.vmachohan.fleet_control.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TraccarEvent {
    private String type;        // e.g. "positionChanged", "deviceOnline"
    private Long deviceId;
    private TraccarPosition position;
    private TraccarDevice device;
}