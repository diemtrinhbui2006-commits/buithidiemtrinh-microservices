package com.example.inventory_service.dto;

public record OrderPlacedItem(
	Long menuItemId,
	String menuItemName,
	Integer quantity,
	String size,
	String sugarLevel,
	String iceLevel
) {
	public OrderPlacedItem(Long menuItemId, Integer quantity) {
		this(menuItemId, null, quantity, "L", "100%", "100%");
	}
}
