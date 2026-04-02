package com.vmachohan.fleet_control;

import org.springframework.boot.SpringApplication;

public class TestFleetControlApplication {

	public static void main(String[] args) {
		SpringApplication.from(FleetControlApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
