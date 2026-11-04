package com.house58.terra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditingService")
public class TerraApplication {
	public static void main(String[] args) {
		SpringApplication.run(TerraApplication.class, args);
	}

}
