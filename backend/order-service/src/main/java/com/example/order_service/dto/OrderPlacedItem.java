package com.example.order_service.dto;

public record OrderPlacedItem(
	Long menuItemId,
	Integer quantity
) {}
