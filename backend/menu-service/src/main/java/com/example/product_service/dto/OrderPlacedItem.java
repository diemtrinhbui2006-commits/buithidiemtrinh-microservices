package com.example.product_service.dto;

public record OrderPlacedItem(
	Long menuItemId,
	Integer quantity
) {}
