package com.brain.help;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BrainHelpApplication {

	public static void main(String[] args) {
		SpringApplication.run(BrainHelpApplication.class, args);
	}
}