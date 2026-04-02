package com.vmachohan.fleet_control.service;

import com.vmachohan.fleet_control.dto.TraccarDevice;
import com.vmachohan.fleet_control.dto.TraccarPosition;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TraccarDeviceService {

    private final WebClient traccarClient;

    public List<TraccarDevice> getAllDevices() {
        return traccarClient.get()
                .uri("/devices")
                .retrieve()
                .bodyToFlux(TraccarDevice.class)
                .collectList()
                .block();
    }

    public void deleteDevice(Long deviceId) {
        traccarClient.delete()
                .uri("/devices/{id}", deviceId)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnSuccess(v -> log.info("Device {} deleted from Traccar", deviceId))
                .doOnError(e -> log.error("Failed to delete Traccar device: {}", e.getMessage()))
                .block();
    }

    public List<TraccarPosition> getLatestPositions(Long deviceId) {
        return traccarClient.get()
                .uri(u -> u.path("/positions")
                        .queryParam("deviceId", deviceId)
                        .build())
                .retrieve()
                .bodyToFlux(TraccarPosition.class)
                .collectList()
                .block();
    }

    public List<TraccarPosition> getPositionHistory(Long deviceId, String from, String to) {
        // from/to format: "2026-04-01T00:00:00Z"
        return traccarClient.get()
                .uri(u -> u.path("/reports/route")
                        .queryParam("deviceId", deviceId)
                        .queryParam("from", from)
                        .queryParam("to", to)
                        .build())
                .retrieve()
                .bodyToFlux(TraccarPosition.class)
                .collectList()
                .block();
    }


    public TraccarDevice createDevice(@NotBlank String name, String traccarDeviceUniqueId) {
        return traccarClient.post()
                .uri("/devices")
                .bodyValue(Map.of("name", name, "uniqueId", traccarDeviceUniqueId))
                .retrieve()
                .bodyToMono(TraccarDevice.class)
                .doOnSuccess(d -> log.info("Device created in Traccar: {}", d.getId()))
                .doOnError(e -> log.error("Failed to create Traccar device: {}", e.getMessage()))
                .block();
    }
}
