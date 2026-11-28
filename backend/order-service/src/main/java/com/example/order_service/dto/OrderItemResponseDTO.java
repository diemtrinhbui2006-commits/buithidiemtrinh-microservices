package com.example.order_service.dto;

import java.math.BigDecimal;

public class OrderItemResponseDTO {

	private Long menuItemId;
	private String productName;
	private BigDecimal unitPrice;
	private Integer quantity;
	private String size;
	private String sugarLevel;
	private String iceLevel;
	private String toppingNotes;
	private BigDecimal subtotal;

	public OrderItemResponseDTO() {
	}

	public OrderItemResponseDTO(Long menuItemId, String productName, BigDecimal unitPrice, Integer quantity, String size, String sugarLevel, String iceLevel, String toppingNotes, BigDecimal subtotal) {
		this.menuItemId = menuItemId;
		this.productName = productName;
		this.unitPrice = unitPrice;
		this.quantity = quantity;
		this.size = size;
		this.sugarLevel = sugarLevel;
		this.iceLevel = iceLevel;
		this.toppingNotes = toppingNotes;
		this.subtotal = subtotal;
	}

	public Long getMenuItemId() {
		return menuItemId;
	}

	public void setMenuItemId(Long menuItemId) {
		this.menuItemId = menuItemId;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(BigDecimal unitPrice) {
		this.unitPrice = unitPrice;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	public String getSize() {
		return size;
	}

	public void setSize(String size) {
		this.size = size;
	}

	public String getSugarLevel() {
		return sugarLevel;
	}

	public void setSugarLevel(String sugarLevel) {
		this.sugarLevel = sugarLevel;
	}

	public String getIceLevel() {
		return iceLevel;
	}

	public void setIceLevel(String iceLevel) {
		this.iceLevel = iceLevel;
	}

	public String getToppingNotes() {
		return toppingNotes;
	}

	public void setToppingNotes(String toppingNotes) {
		this.toppingNotes = toppingNotes;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}

	public void setSubtotal(BigDecimal subtotal) {
		this.subtotal = subtotal;
	}
}
