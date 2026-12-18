package com.example.payment_service.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "loyalty_rewards")
public class LoyaltyReward {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Mã ưu đãi không được để trống")
	@Column(nullable = false, unique = true, length = 40)
	private String code;

	@NotBlank(message = "Tên phần thưởng không được để trống")
	@Column(nullable = false, columnDefinition = "NVARCHAR(120)")
	private String name;

	@NotNull(message = "Số điểm cần đổi không được để trống")
	@Min(value = 1, message = "Số điểm cần đổi phải >= 1")
	@Column(name = "points_required", nullable = false)
	private Integer pointsRequired;

	@Column(name = "discount_amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal discountAmount = BigDecimal.ZERO;

	@Column(columnDefinition = "NVARCHAR(255)")
	private String description;

	@Column(nullable = false)
	private Boolean active = true;

	public LoyaltyReward() {
	}

	public LoyaltyReward(
		Long id,
		String code,
		String name,
		Integer pointsRequired,
		BigDecimal discountAmount,
		String description,
		Boolean active
	) {
		this.id = id;
		this.code = code;
		this.name = name;
		this.pointsRequired = pointsRequired;
		this.discountAmount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
		this.description = description;
		this.active = active != null ? active : true;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getPointsRequired() {
		return pointsRequired;
	}

	public void setPointsRequired(Integer pointsRequired) {
		this.pointsRequired = pointsRequired;
	}

	public BigDecimal getDiscountAmount() {
		return discountAmount;
	}

	public void setDiscountAmount(BigDecimal discountAmount) {
		this.discountAmount = discountAmount;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}
}
