package com.alysson.financial.eventingestor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
		"com.alysson.financial.eventingestor",
		"com.alysson.financial.common"
})
public class EventIngestorApplication {

	public static void main(String[] args) {
		SpringApplication.run(EventIngestorApplication.class, args);
	}

}
