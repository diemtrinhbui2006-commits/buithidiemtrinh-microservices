package com.example.payment_service.dto;

import java.math.BigDecimal;

public record OrderSummaryResponse(
	Long id,
	Long orderId,
	String orderCode,
	String customerName,
	Integer tableNumber,
	String status,
	BigDecimal totalAmount
) {
	public OrderSummaryResponse(
		Long id,
		String orderCode,
		String customerName,
		Integer tableNumber,
		String status,
		BigDecimal totalAmount
	) {
		this(id, id, orderCode, customerName, tableNumber, status, totalAmount);
	}

	public Long resolvedOrderId(Long fallback) {
		if (orderId != null) {
			return orderId;
		}
		if (id != null) {
			return id;
		}
		return fallback;
	}
}
