package com.example.order_service.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record EmailMessageDTO(
	@NotBlank(message = "Mã đơn không được để trống")
	String orderCode,

	@NotBlank(message = "Email khách hàng không được để trống")
	@Email(message = "Email không đúng định dạng")
	String customerEmail,

	@NotBlank(message = "Tên khách hàng không được để trống")
	String customerName,

	@Positive(message = "Tổng tiền phải lớn hơn 0")
	BigDecimal totalAmount
) {}
