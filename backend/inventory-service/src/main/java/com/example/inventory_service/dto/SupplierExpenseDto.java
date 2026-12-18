package com.example.inventory_service.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class SupplierExpenseDto {

	public record SupplierRequest(
		@NotBlank(message = "Tên nhà cung cấp không được để trống")
		@Size(max = 120)
		String name,

		@Size(max = 100)
		String contactName,

		@Size(max = 25)
		String phone,

		@Size(max = 120)
		String email,

		@Size(max = 255)
		String address
	) {}

	public record ExpenseRequest(
		@NotBlank(message = "Mô tả phiếu chi không được để trống")
		@Size(max = 255)
		String description,

		@Size(max = 60)
		String category,

		@NotNull(message = "Số tiền chi không được để trống")
		@Positive(message = "Số tiền chi phải lớn hơn 0")
		BigDecimal amount,

		@Size(max = 30)
		String paymentMethod,

		Long supplierId,
		Long ingredientId,
		BigDecimal stockQuantity
	) {}
}
