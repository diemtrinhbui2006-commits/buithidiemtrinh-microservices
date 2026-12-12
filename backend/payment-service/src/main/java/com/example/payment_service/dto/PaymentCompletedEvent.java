package com.example.payment_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentCompletedEvent(
	Long paymentId,
	String paymentCode,
	Long orderId,
	String orderCode,
	BigDecimal amount,
	String paymentMethod,
	String status,
	LocalDateTime paidAt
) {}
