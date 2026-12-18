package com.example.payment_service.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CustomerLoyaltyDto {

	public record CustomerRequest(
		@NotBlank(message = "Tên khách hàng không được để trống")
		@Size(max = 100)
		String name,

		@NotBlank(message = "Số điện thoại không được để trống")
		@Size(max = 20)
		String phone,

		@Size(max = 120)
		String email
	) {}

	public record RedeemPointsRequest(
		@NotNull(message = "Số điểm đổi không được để trống")
		@Min(value = 1, message = "Số điểm đổi phải >= 1")
		Integer points,

		@Size(max = 255)
		String note
	) {}

	public record RedeemRewardRequest(
		@NotNull(message = "Vui lòng chọn phần thưởng")
		Long rewardId
	) {}

	public record RewardRequest(
		@NotBlank(message = "Mã ưu đãi không được để trống")
		@Size(max = 40)
		String code,

		@NotBlank(message = "Tên phần thưởng không được để trống")
		@Size(max = 120)
		String name,

		@NotNull(message = "Điểm cần đổi không được để trống")
		@Min(value = 1)
		Integer pointsRequired,

		BigDecimal discountAmount,

		@Size(max = 255)
		String description,

		Boolean active
	) {}
}
