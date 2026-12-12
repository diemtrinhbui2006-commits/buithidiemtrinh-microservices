package com.example.inventory_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record IngredientResponse(
	Long id,
	String code,
	String name,
	String unit,
	BigDecimal currentStock,
	BigDecimal minThreshold,
	BigDecimal unitCost,
	Boolean active,
	boolean lowStock,
	LocalDateTime updatedAt
) {}
