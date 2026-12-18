package com.example.payment_service.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "loyalty_entries")
public class LoyaltyEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "customer_id", nullable = false)
	private Long customerId;

	@Column(name = "customer_name", columnDefinition = "NVARCHAR(100)")
	private String customerName;

	@Column(name = "points_change", nullable = false)
	private Integer pointsChange;

	@Column(name = "entry_type", nullable = false, length = 20)
	private String entryType; // EARN, REDEEM

	@Column(name = "reference_code", length = 60)
	private String referenceCode;

	@Column(columnDefinition = "NVARCHAR(255)")
	private String description;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	public LoyaltyEntry() {
	}

	public LoyaltyEntry(
		Long id,
		Long customerId,
		String customerName,
		Integer pointsChange,
		String entryType,
		String referenceCode,
		String description
	) {
		this.id = id;
		this.customerId = customerId;
		this.customerName = customerName;
		this.pointsChange = pointsChange;
		this.entryType = entryType;
		this.referenceCode = referenceCode;
		this.description = description;
		this.createdAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public Integer getPointsChange() {
		return pointsChange;
	}

	public void setPointsChange(Integer pointsChange) {
		this.pointsChange = pointsChange;
	}

	public String getEntryType() {
		return entryType;
	}

	public void setEntryType(String entryType) {
		this.entryType = entryType;
	}

	public String getReferenceCode() {
		return referenceCode;
	}

	public void setReferenceCode(String referenceCode) {
		this.referenceCode = referenceCode;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
