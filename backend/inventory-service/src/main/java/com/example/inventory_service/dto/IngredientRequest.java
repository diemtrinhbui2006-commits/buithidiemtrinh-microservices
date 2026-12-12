package com.example.inventory_service.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record IngredientRequest(
	@NotBlank(message = "Mã nguyên liệu không được để trống")
	@Size(max = 50, message = "Mã nguyên liệu tối đa 50 ký tự")
	String code,

	@NotBlank(message = "Tên nguyên liệu không được để trống")
	@Size(max = 150, message = "Tên nguyên liệu tối đa 150 ký tự")
	String name,

	@NotBlank(message = "Đơn vị tính không được để trống")
	@Size(max = 30, message = "Đơn vị tính tối đa 30 ký tự")
	String unit,

	@NotNull(message = "Số lượng tồn kho không được để trống")
	@PositiveOrZero(message = "Số lượng tồn kho phải >= 0")
	BigDecimal currentStock,

	@NotNull(message = "Ngưỡng cảnh báo tối thiểu không được để trống")
	@PositiveOrZero(message = "Ngưỡng tối thiểu phải >= 0")
	BigDecimal minThreshold,

	@NotNull(message = "Đơn giá nhập không được để trống")
	@PositiveOrZero(message = "Đơn giá nhập phải >= 0")
	BigDecimal unitCost,

	Boolean active
) {}
