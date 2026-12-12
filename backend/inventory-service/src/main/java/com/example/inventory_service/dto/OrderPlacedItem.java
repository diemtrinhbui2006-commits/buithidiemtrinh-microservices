package com.example.inventory_service.dto;

public record OrderPlacedItem(
	Long menuItemId,
	Integer quantity
) {}
