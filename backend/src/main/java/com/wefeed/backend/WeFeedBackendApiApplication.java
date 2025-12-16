package com.wefeed.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WeFeedBackendApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(WeFeedBackendApiApplication.class, args);
		System.out.println("\n=================================");
		System.out.println("✅ WeFeed Backend is running!");
		System.out.println("🌐 API URL: http://localhost:8080");
		System.out.println("=================================\n");
	}
}
