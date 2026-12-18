package com.example.order_service.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TableReservationRequest(
	@NotNull(message = "Số bàn không được để trống")
	@Positive(message = "Số bàn phải lớn hơn 0")
	Integer tableNumber,

	@NotBlank(message = "Tên khách hàng không được để trống")
	@Size(max = 100, message = "Tên khách hàng tối đa 100 ký tự")
	String customerName,

	@Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
	String customerPhone,

	@NotNull(message = "Số khách không được để trống")
	@Min(value = 1, message = "Số khách phải từ 1 trở lên")
	Integer partySize,

	@NotNull(message = "Thời gian đặt bàn không được để trống")
	LocalDateTime reservedAt,

	@Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
	String note
) {}
