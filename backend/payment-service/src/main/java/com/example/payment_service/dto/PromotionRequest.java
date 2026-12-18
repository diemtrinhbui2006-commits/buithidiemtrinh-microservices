package com.example.payment_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record PromotionRequest(
	@NotBlank(message = "Mã khuyến mãi không được để trống")
	@Size(max = 40)
	String code,

	@NotBlank(message = "Tên chương trình không được để trống")
	@Size(max = 120)
	String name,

	@NotBlank(message = "Loại giảm giá không được để trống")
	String discountType, // PERCENT, AMOUNT

	@NotNull(message = "Giá trị giảm không được để trống")
	@Positive(message = "Giá trị giảm phải > 0")
	BigDecimal discountValue,

	@PositiveOrZero(message = "Đơn tối thiểu phải >= 0")
	BigDecimal minimumSpend,

	LocalDateTime startsAt,
	LocalDateTime endsAt,
	Integer usageLimit,
	Boolean active
) {}
