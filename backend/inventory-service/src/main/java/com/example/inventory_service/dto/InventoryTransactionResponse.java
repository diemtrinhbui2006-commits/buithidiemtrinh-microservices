package com.example.inventory_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InventoryTransactionResponse(
	Long id,
	Long ingredientId,
	String ingredientCode,
	String ingredientName,
	String transactionType,
	BigDecimal quantity,
	String referenceCode,
	String note,
	LocalDateTime createdAt
) {}
