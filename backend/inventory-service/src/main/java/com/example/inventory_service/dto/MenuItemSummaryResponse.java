package com.example.inventory_service.dto;

import java.math.BigDecimal;

public record MenuItemSummaryResponse(
	Long id,
	String name,
	BigDecimal price,
	Boolean isAvailable,
	Integer stockQuantity
) {}
