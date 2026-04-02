package com.vmachohan.fleet_control.controller;

import com.vmachohan.fleet_control.dto.TraccarDevice;
import com.vmachohan.fleet_control.service.TraccarDeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


public class TraccarDeviceController {

    private final TraccarDeviceService service;

    private TraccarDeviceController(TraccarDeviceService service){
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TraccarDevice> createTraccarDevice(@RequestBody TraccarDevice device){
        TraccarDevice newDevice = service.createDevice(device.getName(), device.getUniqueId());

        return ResponseEntity.status(201).body(newDevice);
    }
}
