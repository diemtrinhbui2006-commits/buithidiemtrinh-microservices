package com.example.payment_service.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "customers")
public class Customer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Tên khách hàng không được để trống")
	@Column(nullable = false, columnDefinition = "NVARCHAR(100)")
	private String name;

	@NotBlank(message = "Số điện thoại không được để trống")
	@Column(nullable = false, unique = true, length = 20)
	private String phone;

	@Column(length = 120)
	private String email;

	@Column(name = "loyalty_points", nullable = false)
	private Integer loyaltyPoints = 0;

	@Column(nullable = false, length = 20)
	private String tier = "SILVER"; // SILVER, GOLD, DIAMOND

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	public Customer() {
	}

	public Customer(Long id, String name, String phone, String email, Integer loyaltyPoints, String tier) {
		this.id = id;
		this.name = name;
		this.phone = phone;
		this.email = email;
		this.loyaltyPoints = loyaltyPoints != null ? loyaltyPoints : 0;
		this.tier = tier != null ? tier : "SILVER";
		this.createdAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Integer getLoyaltyPoints() {
		return loyaltyPoints;
	}

	public void setLoyaltyPoints(Integer loyaltyPoints) {
		this.loyaltyPoints = loyaltyPoints;
	}

	public String getTier() {
		return tier;
	}

	public void setTier(String tier) {
		this.tier = tier;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
