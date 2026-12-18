package com.example.order_service.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record QrGuestOrderRequest(
	@Size(max = 100)
	String customerName,

	@Size(max = 20)
	String customerPhone,

	@Size(max = 255)
	String note,

	@NotEmpty(message = "Vui lòng chọn ít nhất 1 món nước")
	List<@NotNull @Valid OrderItemRequestDTO> items
) {
	public record QrGuestItemSummary(
		Long menuItemId,
		String productName,
		BigDecimal unitPrice,
		Integer quantity,
		String size,
		String sugarLevel,
		String iceLevel,
		String toppingNotes,
		BigDecimal subtotal
	) {}
}
