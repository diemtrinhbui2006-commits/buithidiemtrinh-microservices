package com.example.payment_service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DataInitializer {

	@Bean
	CommandLineRunner initPaymentDatabase(JdbcTemplate jdbcTemplate) {
		return args -> {
			try {
				jdbcTemplate.execute("ALTER TABLE payments ALTER COLUMN note NVARCHAR(255) NULL");
			} catch (Exception e) {
				System.err.println("NVARCHAR column check skipped: " + e.getMessage());
			}
		};
	}
}
