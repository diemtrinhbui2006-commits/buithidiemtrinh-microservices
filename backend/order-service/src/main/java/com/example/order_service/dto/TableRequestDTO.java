package com.example.order_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TableRequestDTO(
	@NotNull(message = "Số bàn không được để trống")
	@Positive(message = "Số bàn phải lớn hơn 0")
	Integer tableNumber,

	@NotBlank(message = "Tên bàn không được để trống")
	@Size(max = 50, message = "Tên bàn tối đa 50 ký tự")
	String name,

	@NotNull(message = "Số chỗ ngồi không được để trống")
	@Min(value = 1, message = "Số chỗ ngồi phải từ 1 trở lên")
	Integer capacity,

	String status,

	@Size(max = 100, message = "Khu vực tối đa 100 ký tự")
	String location
) {}
