package com.example.projet_mission;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ProjetMissionApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProjetMissionApplication.class, args);
	}

}
