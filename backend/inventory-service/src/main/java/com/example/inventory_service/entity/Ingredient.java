package com.example.inventory_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "ingredients")
public class Ingredient {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 50)
	private String code;

	@Column(nullable = false, length = 150)
	private String name;

	@Column(nullable = false, length = 30)
	private String unit;

	@Column(name = "current_stock", nullable = false, precision = 12, scale = 2)
	private BigDecimal currentStock = BigDecimal.ZERO;

	@Column(name = "min_threshold", nullable = false, precision = 12, scale = 2)
	private BigDecimal minThreshold = BigDecimal.ZERO;

	@Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
	private BigDecimal unitCost = BigDecimal.ZERO;

	@Column(nullable = false)
	private Boolean active = true;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt = LocalDateTime.now();

	public Ingredient() {
	}

	public Ingredient(
		Long id,
		String code,
		String name,
		String unit,
		BigDecimal currentStock,
		BigDecimal minThreshold,
		BigDecimal unitCost,
		Boolean active
	) {
		this.id = id;
		this.code = code;
		this.name = name;
		this.unit = unit;
		this.currentStock = currentStock;
		this.minThreshold = minThreshold;
		this.unitCost = unitCost;
		this.active = active;
		this.updatedAt = LocalDateTime.now();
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

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public BigDecimal getCurrentStock() {
		return currentStock;
	}

	public void setCurrentStock(BigDecimal currentStock) {
		this.currentStock = currentStock;
	}

	public BigDecimal getMinThreshold() {
		return minThreshold;
	}

	public void setMinThreshold(BigDecimal minThreshold) {
		this.minThreshold = minThreshold;
	}

	public BigDecimal getUnitCost() {
		return unitCost;
	}

	public void setUnitCost(BigDecimal unitCost) {
		this.unitCost = unitCost;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
}
