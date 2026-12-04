package com.example.product_service.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MenuItemRequest(
	@NotBlank(message = "Tên món nước không được để trống")
	@Size(max = 200, message = "Tên món nước tối đa 200 ký tự")
	String name,

	String description,

	@NotNull(message = "Đơn giá không được để trống")
	@Positive(message = "Đơn giá phải lớn hơn 0")
	BigDecimal price,

	Boolean isAvailable,

	Long categoryId
) {}
