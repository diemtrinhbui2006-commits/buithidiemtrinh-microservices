package com.example.payment_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
	Long id,
	String paymentCode,
	Long orderId,
	String orderCode,
	BigDecimal amount,
	String paymentMethod,
	String status,
	String note,
	LocalDateTime paidAt,
	LocalDateTime createdAt,
	BigDecimal subtotal,
	BigDecimal discount,
	String promotionCode,
	Long customerId
) {
	public PaymentResponse(
		Long id,
		String paymentCode,
		Long orderId,
		String orderCode,
		BigDecimal amount,
		String paymentMethod,
		String status,
		String note,
		LocalDateTime paidAt,
		LocalDateTime createdAt
	) {
		this(
			id,
			paymentCode,
			orderId,
			orderCode,
			amount,
			paymentMethod,
			status,
			note,
			paidAt,
			createdAt,
			amount,
			BigDecimal.ZERO,
			null,
			null
		);
	}
}
