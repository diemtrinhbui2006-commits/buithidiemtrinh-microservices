package com.example.order_service.entity;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "qr_guest_order_items")
public class QrGuestOrderItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "guest_order_id", nullable = false)
	@JsonIgnore
	private QrGuestOrder guestOrder;

	@Column(name = "menu_item_id", nullable = false)
	private Long menuItemId;

	@Column(name = "product_name", nullable = false, columnDefinition = "NVARCHAR(150)")
	private String productName;

	@Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
	private BigDecimal unitPrice = BigDecimal.ZERO;

	@Column(nullable = false)
	private Integer quantity = 1;

	@Column(length = 20)
	private String size = "M";

	@Column(name = "sugar_level", length = 20)
	private String sugarLevel = "100%";

	@Column(name = "ice_level", length = 20)
	private String iceLevel = "100%";

	@Column(name = "topping_notes", columnDefinition = "NVARCHAR(255)")
	private String toppingNotes;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal subtotal = BigDecimal.ZERO;

	public QrGuestOrderItem() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public QrGuestOrder getGuestOrder() {
		return guestOrder;
	}

	public void setGuestOrder(QrGuestOrder guestOrder) {
		this.guestOrder = guestOrder;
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
