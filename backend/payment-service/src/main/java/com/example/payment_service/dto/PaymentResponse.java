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
	LocalDateTime createdAt
) {}
