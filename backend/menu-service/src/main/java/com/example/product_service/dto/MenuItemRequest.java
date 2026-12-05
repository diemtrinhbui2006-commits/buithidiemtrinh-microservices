package com.example.product_service.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MenuItemRequest(
	@NotBlank(message = "Tên món nước không được để trống")
	@Size(max = 150, message = "Tên món nước tối đa 150 ký tự")
	String name,

	String description,

	@NotNull(message = "Đơn giá không được để trống")
	@Positive(message = "Đơn giá phải lớn hơn 0")
	BigDecimal price,

	Boolean isAvailable,

	@Size(max = 255, message = "Đường dẫn hình ảnh tối đa 255 ký tự")
	String imageUrl,

	@NotNull(message = "Vui lòng chọn danh mục cho món nước")
	@Positive(message = "Mã danh mục phải lớn hơn 0")
	Long categoryId,

	@Min(value = 0, message = "Số lượng tồn không được âm")
	Integer stockQuantity
) {}
