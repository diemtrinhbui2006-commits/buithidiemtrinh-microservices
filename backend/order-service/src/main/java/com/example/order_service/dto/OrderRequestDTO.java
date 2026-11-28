package com.example.order_service.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class OrderRequestDTO {

	@NotNull(message = "Số bàn không được để trống")
	private Integer tableNumber;

	@NotBlank(message = "Tên khách hàng không được để trống")
	private String customerName;

	private String customerPhone;

	private String orderType = "DINE_IN"; // DINE_IN (tai ban), TAKE_AWAY (mang ve)

	@NotEmpty(message = "Phiếu gọi món phải có ít nhất 1 món nước")
	@Valid
	private List<OrderItemRequestDTO> items;

	public OrderRequestDTO() {
	}

	public OrderRequestDTO(Integer tableNumber, String customerName, String customerPhone, String orderType, List<OrderItemRequestDTO> items) {
		this.tableNumber = tableNumber;
		this.customerName = customerName;
		this.customerPhone = customerPhone;
		this.orderType = orderType;
		this.items = items;
	}

	public Integer getTableNumber() {
		return tableNumber;
	}

	public void setTableNumber(Integer tableNumber) {
		this.tableNumber = tableNumber;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getCustomerPhone() {
		return customerPhone;
	}

	public void setCustomerPhone(String customerPhone) {
		this.customerPhone = customerPhone;
	}

	public String getOrderType() {
		return orderType;
	}

	public void setOrderType(String orderType) {
		this.orderType = orderType;
	}

	public List<OrderItemRequestDTO> getItems() {
		return items;
	}

	public void setItems(List<OrderItemRequestDTO> items) {
		this.items = items;
	}
}
