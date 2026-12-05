package com.example.product_service.dto;

import java.math.BigDecimal;

public record MenuItemResponse(
	Long id,
	String name,
	String description,
	BigDecimal price,
	Boolean isAvailable,
	String imageUrl,
	Long categoryId,
	String categoryName,
	Integer stockQuantity,
	Integer orderCount
) {}
