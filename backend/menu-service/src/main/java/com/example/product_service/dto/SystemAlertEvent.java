package com.example.product_service.dto;

import java.time.LocalDateTime;

public record SystemAlertEvent(
	String sourceService,
	String alertType,
	int itemCount,
	String message,
	LocalDateTime createdAt
) {}
