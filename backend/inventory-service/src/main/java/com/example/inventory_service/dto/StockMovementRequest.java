package com.example.inventory_service.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockMovementRequest(
	@NotBlank(message = "Loại giao dịch (IMPORT / EXPORT) không được để trống")
	String transactionType,

	@NotNull(message = "Số lượng không được để trống")
	@Positive(message = "Số lượng phải lớn hơn 0")
	BigDecimal quantity,

	String referenceCode,
	String note
) {}
