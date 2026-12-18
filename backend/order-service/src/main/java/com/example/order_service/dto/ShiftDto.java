package com.example.order_service.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class ShiftDto {

	public record OpenShiftRequest(
		@Size(max = 60)
		String staffUsername,

		@Size(max = 100)
		String staffName,

		@NotNull(message = "Tiền đầu ca không được để trống")
		@PositiveOrZero(message = "Tiền đầu ca phải >= 0")
		BigDecimal openingCash,

		@Size(max = 255)
		String note
	) {}

	public record CloseShiftRequest(
		@NotNull(message = "Tiền thực tế cuối ca không được để trống")
		@PositiveOrZero(message = "Tiền cuối ca phải >= 0")
		BigDecimal closingCash,

		@Size(max = 255)
		String note
	) {}
}
