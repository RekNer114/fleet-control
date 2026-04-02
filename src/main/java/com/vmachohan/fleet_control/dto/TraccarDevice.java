package com.vmachohan.fleet_control.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TraccarDevice {
    private Long id;
    private String name;
    private String uniqueId;
    private String status;
}

