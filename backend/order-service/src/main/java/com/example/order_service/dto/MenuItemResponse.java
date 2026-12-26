package com.example.order_service.dto;

import java.math.BigDecimal;

public record MenuItemResponse(
	Long id,
	String name,
	BigDecimal price,
	Boolean isAvailable,
	Integer stockQuantity,
	String categoryName
) {
	public MenuItemResponse(
		Long id,
		String name,
		BigDecimal price,
		Boolean isAvailable,
		Integer stockQuantity
	) {
		this(id, name, price, isAvailable, stockQuantity, null);
	}
}
