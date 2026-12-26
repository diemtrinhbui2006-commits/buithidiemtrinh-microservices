package com.example.order_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class OrderItemRequestDTO {

	@NotNull(message = "Mã món nước (menuItemId) không được để trống")
	@Positive(message = "Mã món nước phải lớn hơn 0")
	private Long menuItemId;

	@NotNull(message = "Số lượng không được để trống")
	@Min(value = 1, message = "Số lượng món phải từ 1 trở lên")
	private Integer quantity = 1;

	private String size = "L"; // M, L, XL, 2XL, ALL
	private String sugarLevel = "100%"; // 0%, 30%, 50%, 70%, 100%
	private String iceLevel = "100%"; // 0%, 50%, 100%
	private String toppingNotes;

	public OrderItemRequestDTO() {
	}

	public OrderItemRequestDTO(Long menuItemId, Integer quantity, String size, String sugarLevel, String iceLevel, String toppingNotes) {
		this.menuItemId = menuItemId;
		this.quantity = quantity;
		this.size = size;
		this.sugarLevel = sugarLevel;
		this.iceLevel = iceLevel;
		this.toppingNotes = toppingNotes;
	}

	public Long getMenuItemId() {
		return menuItemId;
	}

	public void setMenuItemId(Long menuItemId) {
		this.menuItemId = menuItemId;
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
}
