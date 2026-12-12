package com.example.inventory_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "inventory_transactions")
public class InventoryTransaction {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ingredient_id", nullable = false)
	private Ingredient ingredient;

	@Column(name = "transaction_type", nullable = false, length = 30)
	private String transactionType; // IMPORT, EXPORT, DEDUCT_ORDER

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal quantity;

	@Column(name = "reference_code", length = 60)
	private String referenceCode;

	@Column(length = 255)
	private String note;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	public InventoryTransaction() {
	}

	public InventoryTransaction(
		Long id,
		Ingredient ingredient,
		String transactionType,
		BigDecimal quantity,
		String referenceCode,
		String note
	) {
		this.id = id;
		this.ingredient = ingredient;
		this.transactionType = transactionType;
		this.quantity = quantity;
		this.referenceCode = referenceCode;
		this.note = note;
		this.createdAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Ingredient getIngredient() {
		return ingredient;
	}

	public void setIngredient(Ingredient ingredient) {
		this.ingredient = ingredient;
	}

	public String getTransactionType() {
		return transactionType;
	}

	public void setTransactionType(String transactionType) {
		this.transactionType = transactionType;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public String getReferenceCode() {
		return referenceCode;
	}

	public void setReferenceCode(String referenceCode) {
		this.referenceCode = referenceCode;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
