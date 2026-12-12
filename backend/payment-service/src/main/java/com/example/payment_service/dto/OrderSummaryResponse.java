package com.example.payment_service.dto;

import java.math.BigDecimal;

public record OrderSummaryResponse(
	Long id,
	String orderCode,
	String customerName,
	Integer tableNumber,
	String status,
	BigDecimal totalAmount
) {}
