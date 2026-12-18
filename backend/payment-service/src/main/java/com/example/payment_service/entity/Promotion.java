package com.example.payment_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "promotions")
public class Promotion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Mã khuyến mãi không được để trống")
	@Column(nullable = false, unique = true, length = 40)
	private String code;

	@NotBlank(message = "Tên chương trình không được để trống")
	@Column(nullable = false, columnDefinition = "NVARCHAR(120)")
	private String name;

	@Column(name = "discount_type", nullable = false, length = 20)
	private String discountType = "PERCENT"; // PERCENT, AMOUNT

	@NotNull(message = "Giá trị giảm không được để trống")
	@Column(name = "discount_value", nullable = false, precision = 12, scale = 2)
	private BigDecimal discountValue = BigDecimal.ZERO;

	@Column(name = "minimum_spend", nullable = false, precision = 12, scale = 2)
	private BigDecimal minimumSpend = BigDecimal.ZERO;

	@Column(name = "starts_at")
	private LocalDateTime startsAt;

	@Column(name = "ends_at")
	private LocalDateTime endsAt;

	@Column(name = "usage_limit")
	private Integer usageLimit;

	@Column(name = "usage_count", nullable = false)
	private Integer usageCount = 0;

	@Column(nullable = false)
	private Boolean active = true;

	public Promotion() {
	}

	public Promotion(
		Long id,
		String code,
		String name,
		String discountType,
		BigDecimal discountValue,
		BigDecimal minimumSpend,
		Integer usageLimit,
		Boolean active
	) {
		this.id = id;
		this.code = code;
		this.name = name;
		this.discountType = discountType;
		this.discountValue = discountValue;
		this.minimumSpend = minimumSpend != null ? minimumSpend : BigDecimal.ZERO;
		this.usageLimit = usageLimit;
		this.usageCount = 0;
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

	public String getDiscountType() {
		return discountType;
	}

	public void setDiscountType(String discountType) {
		this.discountType = discountType;
	}

	public BigDecimal getDiscountValue() {
		return discountValue;
	}

	public void setDiscountValue(BigDecimal discountValue) {
		this.discountValue = discountValue;
	}

	public BigDecimal getMinimumSpend() {
		return minimumSpend;
	}

	public void setMinimumSpend(BigDecimal minimumSpend) {
		this.minimumSpend = minimumSpend;
	}

	public LocalDateTime getStartsAt() {
		return startsAt;
	}

	public void setStartsAt(LocalDateTime startsAt) {
		this.startsAt = startsAt;
	}

	public LocalDateTime getEndsAt() {
		return endsAt;
	}

	public void setEndsAt(LocalDateTime endsAt) {
		this.endsAt = endsAt;
	}

	public Integer getUsageLimit() {
		return usageLimit;
	}

	public void setUsageLimit(Integer usageLimit) {
		this.usageLimit = usageLimit;
	}

	public Integer getUsageCount() {
		return usageCount;
	}

	public void setUsageCount(Integer usageCount) {
		this.usageCount = usageCount;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}
}
