package com.example.trailtales;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class TrailtalesApplication {

	private static final Logger logger = LoggerFactory.getLogger(TrailtalesApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(TrailtalesApplication.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void onApplicationReady() {
		logger.info("TrailTales server started and ready at http://localhost:8080");
	}

}
