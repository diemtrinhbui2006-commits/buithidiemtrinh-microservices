package com.example.inventory_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "expenses")
public class Expense {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Mô tả phiếu chi không được để trống")
	@Column(nullable = false, length = 255)
	private String description;

	@Column(nullable = false, length = 60)
	private String category = "INGREDIENT"; // INGREDIENT, UTILITY, SALARY, OTHER

	@NotNull(message = "Số tiền chi không được để trống")
	@Positive(message = "Số tiền chi phải lớn hơn 0")
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(name = "payment_method", length = 30)
	private String paymentMethod = "CASH";

	@Column(name = "supplier_id")
	private Long supplierId;

	@Column(name = "supplier_name", length = 120)
	private String supplierName;

	@Column(name = "ingredient_id")
	private Long ingredientId;

	@Column(name = "ingredient_name", length = 150)
	private String ingredientName;

	@Column(name = "stock_quantity", precision = 12, scale = 2)
	private BigDecimal stockQuantity;

	@Column(name = "incurred_at", nullable = false)
	private LocalDateTime incurredAt = LocalDateTime.now();

	public Expense() {
	}

	public Expense(
		Long id,
		String description,
		String category,
		BigDecimal amount,
		String paymentMethod,
		Long supplierId,
		String supplierName,
		Long ingredientId,
		String ingredientName,
		BigDecimal stockQuantity
	) {
		this.id = id;
		this.description = description;
		this.category = category;
		this.amount = amount;
		this.paymentMethod = paymentMethod;
		this.supplierId = supplierId;
		this.supplierName = supplierName;
		this.ingredientId = ingredientId;
		this.ingredientName = ingredientName;
		this.stockQuantity = stockQuantity;
		this.incurredAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public Long getSupplierId() {
		return supplierId;
	}

	public void setSupplierId(Long supplierId) {
		this.supplierId = supplierId;
	}

	public String getSupplierName() {
		return supplierName;
	}

	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
	}

	public Long getIngredientId() {
		return ingredientId;
	}

	public void setIngredientId(Long ingredientId) {
		this.ingredientId = ingredientId;
	}

	public String getIngredientName() {
		return ingredientName;
	}

	public void setIngredientName(String ingredientName) {
		this.ingredientName = ingredientName;
	}

	public BigDecimal getStockQuantity() {
		return stockQuantity;
	}

	public void setStockQuantity(BigDecimal stockQuantity) {
		this.stockQuantity = stockQuantity;
	}

	public LocalDateTime getIncurredAt() {
		return incurredAt;
	}

	public void setIncurredAt(LocalDateTime incurredAt) {
		this.incurredAt = incurredAt;
	}
}
