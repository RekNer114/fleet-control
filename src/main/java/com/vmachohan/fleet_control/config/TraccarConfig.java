package com.vmachohan.fleet_control.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Base64;

@Configuration
public class TraccarConfig {

    @Value("${traccar.base-url}")
    private String baseUrl;

    @Value("${traccar.username}")
    private String username;

    @Value("${traccar.password}")
    private String password;

    @Bean
    public WebClient traccarClient(){
        String credentials = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());

        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Basic " + credentials)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}
