package com.example.payment_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PaymentRequest(
	@NotNull(message = "Mã đơn hàng (orderId) không được để trống")
	@Positive(message = "Mã đơn hàng phải lớn hơn 0")
	Long orderId,

	@NotBlank(message = "Phương thức thanh toán không được để trống")
	String paymentMethod,

	@Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
	String note,

	@Size(max = 40, message = "Mã khuyến mãi tối đa 40 ký tự")
	String promotionCode,

	Long customerId
) {
	public PaymentRequest(Long orderId, String paymentMethod, String note) {
		this(orderId, paymentMethod, note, null, null);
	}
}
